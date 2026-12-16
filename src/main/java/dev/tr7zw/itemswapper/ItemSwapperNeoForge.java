package dev.tr7zw.itemswapper;

import java.util.Map;
import java.util.WeakHashMap;

import dev.tr7zw.itemswapper.config.ConfigManager;
import dev.tr7zw.itemswapper.packets.*;
import dev.tr7zw.itemswapper.server.ServerItemHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/** Optional channels: a client can still switch ordinary slots on an unmodified server. */
@Mod(ItemSwapperBase.MODID)
public final class ItemSwapperNeoForge {
    private static final int LEGACY_CHANNEL_WAIT_TICKS = 100;
    private final Map<ServerPlayer, Integer> pendingLegacy = new WeakHashMap<>();
    private final ServerItemHandler items = new ServerItemHandler();

    public ItemSwapperNeoForge(IEventBus bus) {
        bus.addListener(this::registerPayloads);
        NeoForge.EVENT_BUS.addListener(this::onLogin);
        NeoForge.EVENT_BUS.addListener(this::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(this::onLogout);
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registry = event.registrar("1").optional();
        registry.playToServer(new CustomPacketPayload.Type<>(SwapItemPayload.ID),
                StreamCodec.ofMember(SwapItemPayload::write, SwapItemPayload::new),
                (msg, ctx) -> items.swapItem((ServerPlayer) ctx.player(), msg));
        registry.playToServer(new CustomPacketPayload.Type<>(StoreInShulkerPayload.ID),
                StreamCodec.ofMember(StoreInShulkerPayload::write, StoreInShulkerPayload::new),
                (msg, ctx) -> items.storeInShulker((ServerPlayer) ctx.player(), msg));
        registry.playToServer(new CustomPacketPayload.Type<>(RefillItemPayload.ID),
                StreamCodec.ofMember(RefillItemPayload::write, RefillItemPayload::new),
                (msg, ctx) -> items.refillSlot((ServerPlayer) ctx.player(), msg));
        registry.playToClient(new CustomPacketPayload.Type<>(ShulkerSupportPayload.ID),
                StreamCodec.ofMember(ShulkerSupportPayload::write, ShulkerSupportPayload::new),
                (msg, ctx) -> ItemSwapperSharedMod.instance.setEnableShulkers(msg.enabled()));
        registry.playToClient(new CustomPacketPayload.Type<>(RefillSupportPayload.ID),
                StreamCodec.ofMember(RefillSupportPayload::write, RefillSupportPayload::new),
                (msg, ctx) -> ItemSwapperSharedMod.instance.setEnableRefill(msg.enabled()));
        registry.playToClient(new CustomPacketPayload.Type<>(DisableModPayload.ID),
                StreamCodec.ofMember(DisableModPayload::write, DisableModPayload::new),
                (msg, ctx) -> ItemSwapperSharedMod.instance.setModDisabled(msg.enabled()));
    }

    private void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        // Fabric can register its ItemSwapper channels in PLAY, after this login event.
        // Wait briefly for an explicit subscription; never send mod data to an unmodded client.
        if (!announceSupport(player) && player.connection.getConnectionType().isOther()) {
            pendingLegacy.put(player, LEGACY_CHANNEL_WAIT_TICKS);
        }
    }

    private void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Integer remaining = pendingLegacy.get(player);
        if (remaining == null) return;
        if (announceSupport(player) || remaining <= 1) {
            pendingLegacy.remove(player);
        } else {
            pendingLegacy.put(player, remaining - 1);
        }
    }

    private void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) pendingLegacy.remove(player);
    }

    private static boolean announceSupport(ServerPlayer player) {
        var config = ConfigManager.getInstance().getConfig();
        if (config.serverPreventModUsage) {
            if (!NetworkRegistry.hasChannel(player.connection, DisableModPayload.ID)) return false;
            PacketDistributor.sendToPlayer(player, new DisableModPayload(true));
        } else {
            if (!NetworkRegistry.hasChannel(player.connection, ShulkerSupportPayload.ID)
                    || !NetworkRegistry.hasChannel(player.connection, RefillSupportPayload.ID)) return false;
            // Advertise capability even when the local preference is off at login.
            // Both client and server still check their disableShulkers setting on each operation.
            PacketDistributor.sendToPlayer(player, new ShulkerSupportPayload(true));
            PacketDistributor.sendToPlayer(player, new RefillSupportPayload(true));
        }
        return true;
    }
}
