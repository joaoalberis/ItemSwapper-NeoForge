package dev.tr7zw.itemswapper.mixin;

import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.tr7zw.itemswapper.ItemSwapperSharedMod;
import dev.tr7zw.itemswapper.ItemSwapperUI;
import dev.tr7zw.itemswapper.config.ConfigManager;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyConflictContext;

@Mixin(KeyMapping.class)
public class KeyMappingMixin {

    @Shadow
    private static Map<String, KeyMapping> ALL;
    private static final ConfigManager configManager = ConfigManager.getInstance();

    @Unique
    private static final IKeyConflictContext itemswapper$OVERLAY_MOVEMENT = new IKeyConflictContext() {
        @Override
        public boolean isActive() {
            return true;
        }

        @Override
        public boolean conflicts(IKeyConflictContext other) {
            return other == this || KeyConflictContext.IN_GAME.conflicts(other);
        }
    };

    @Inject(method = "getKeyConflictContext", at = @At("RETURN"), cancellable = true, remap = false)
    private void itemswapper$allowMovementInOverlay(CallbackInfoReturnable<IKeyConflictContext> cir) {
        // NeoForge suppresses IN_GAME bindings while a screen is open. This overlay
        // can pass movement through, but attack, use and other bindings stay untouched.
        if (cir.getReturnValue() != KeyConflictContext.IN_GAME || !configManager.getConfig().allowWalkingWithUI) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        if (client == null || !(client.screen instanceof ItemSwapperUI) || client.options == null) {
            return;
        }
        KeyMapping binding = (KeyMapping) (Object) this;
        var options = client.options;
        if (binding == options.keyUp || binding == options.keyDown || binding == options.keyLeft
                || binding == options.keyRight || binding == options.keyJump || binding == options.keyShift
                || binding == options.keySprint) {
            cir.setReturnValue(itemswapper$OVERLAY_MOVEMENT);
        }
    }

    @Inject(method = "releaseAll", at = @At("HEAD"), cancellable = true)
    private static void releaseAll(CallbackInfo ci) {
        if (Minecraft.getInstance().screen instanceof ItemSwapperUI) {
            if (!configManager.getConfig().allowWalkingWithUI) {
                // stop walking now
                for (KeyMapping keyMapping : ALL.values())
                    if (!(keyMapping.same(ItemSwapperSharedMod.instance.getKeybind())
                            || keyMapping.same(ItemSwapperSharedMod.instance.getInventoryKeybind()))) {
                        keyMapping.setDown(false);
                    }
            }
            ci.cancel();
        }
    }

}
