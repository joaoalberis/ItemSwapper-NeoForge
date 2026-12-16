package dev.tr7zw.itemswapper;

import java.util.Set;

import dev.tr7zw.itemswapper.compat.AmecsAPISupport;
import dev.tr7zw.itemswapper.compat.ControlifySupport;
import dev.tr7zw.itemswapper.compat.MidnightControlsSupport;
import dev.tr7zw.itemswapper.compat.ViveCraftSupport;
import dev.tr7zw.itemswapper.manager.SwapperResourceLoader;
import dev.tr7zw.itemswapper.packets.DisableModPayload;
import dev.tr7zw.itemswapper.packets.RefillSupportPayload;
import dev.tr7zw.itemswapper.packets.ShulkerSupportPayload;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.network.payload.MinecraftRegisterPayload;
import net.neoforged.neoforge.network.payload.MinecraftUnregisterPayload;

/** Physical-client entry point: never load Minecraft client types on a dedicated server. */
@Mod(value = ItemSwapperBase.MODID, dist = Dist.CLIENT)
public final class ItemSwapperMod extends ItemSwapperSharedMod {
    private final IEventBus modBus;

    public ItemSwapperMod(IEventBus modBus, ModContainer container) {
        this.modBus = modBus;
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (ignored, parent) -> ConfigScreenProvider.createConfigScreen(parent));
        init();
    }

    @Override
    public void initModloader() {
        modBus.addListener((RegisterKeyMappingsEvent event) -> {
            event.register(keybind);
            event.register(openInventoryKeybind);
            // Register on the physical client only, before MidnightControls initializes its bindings.
            if (ModList.get().isLoaded("controlify")) {
                ControlifySupport.register();
            }
            if (ModList.get().isLoaded("midnightcontrols")) {
                MidnightControlsSupport.register();
            }
        });
        modBus.addListener((RegisterClientReloadListenersEvent event) ->
                event.registerReloadListener(new SwapperResourceLoader()));
        modBus.addListener((AddPackFindersEvent event) -> event.addPackFinders(
                ResourceLocation.fromNamespaceAndPath(MODID, "resourcepacks/default"),
                PackType.CLIENT_RESOURCES, Component.translatable("text.itemswapper.resourcepack.default"),
                PackSource.BUILT_IN, false, Pack.Position.BOTTOM));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Pre event) -> clientTick());
        NeoForge.EVENT_BUS.addListener(this::announceLegacyChannels);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> resetConnectionSupport());
        if (ModList.get().isLoaded("amecsapi")) {
            AmecsAPISupport.getInstance().init();
        }
        if (ModList.get().isLoaded("vivecraft") && !ModList.get().isLoaded("midnightcontrols")) {
            ViveCraftSupport.getInstance().init();
        }
    }

    private void announceLegacyChannels(ClientPlayerNetworkEvent.LoggingIn event) {
        var connection = event.getPlayer().connection;
        if (connection.getConnectionType().isOther()) {
            // Some Bukkit implementations record NeoForge's CONFIGURATION registration
            // before they can answer in PLAY, then ignore duplicate announcements.
            // Refresh only our own subscriptions after joining so they can answer now.
            var channels = Set.of(ShulkerSupportPayload.ID, RefillSupportPayload.ID, DisableModPayload.ID);
            connection.send(new ServerboundCustomPayloadPacket(new MinecraftUnregisterPayload(channels)));
            connection.send(new ServerboundCustomPayloadPacket(new MinecraftRegisterPayload(channels)));
        }
    }
}
