package dev.tr7zw.itemswapper.compat;

import org.lwjgl.glfw.GLFW;

import dev.tr7zw.itemswapper.ItemSwapperBase;
import dev.tr7zw.itemswapper.ItemSwapperSharedMod;
import dev.tr7zw.itemswapper.ItemSwapperUI;
import dev.tr7zw.itemswapper.config.ConfigManager;
import eu.midnightdust.midnightcontrols.client.MidnightControlsClient;
import eu.midnightdust.midnightcontrols.client.compat.CompatHandler;
import eu.midnightdust.midnightcontrols.client.compat.MidnightControlsCompat;
import eu.midnightdust.midnightcontrols.client.controller.ButtonBinding;
import eu.midnightdust.midnightcontrols.client.controller.ButtonCategory;
import eu.midnightdust.midnightcontrols.client.controller.InputManager;
import eu.midnightdust.midnightcontrols.client.enums.ButtonState;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

/** NeoForge bindings matching the six actions in ItemSwapper 0.10.1. */
public final class MidnightControlsSupport implements CompatHandler {
    public static void register() {
        MidnightControlsCompat.registerCompatHandler(new MidnightControlsSupport());
    }

    @Override
    public void handle(MidnightControlsClient mod) {
        // Keep the upstream spelling: this is a persistent binding/configuration identifier.
        ButtonCategory category = InputManager.registerCategory(
                ResourceLocation.fromNamespaceAndPath("itemswapper", "controlls"));
        new ButtonBinding.Builder("key.itemswapper.itemswitcher")
                .buttons(GLFW.GLFW_GAMEPAD_BUTTON_DPAD_UP).category(category)
                .linkKeybind(ItemSwapperSharedMod.instance.getKeybind())
                .filter(button -> Minecraft.getInstance().screen == null || isOverlay())
                .action((client, button, value, action) -> {
                    button.asKeyBinding().ifPresent(binding -> binding.setDown(button.isButtonDown()));
                    return true;
                }).register();
        new ButtonBinding.Builder("key.itemswapper.toggleitem")
                .buttons(GLFW.GLFW_GAMEPAD_BUTTON_X).category(category)
                .linkKeybind(ItemSwapperSharedMod.instance.getKeybind())
                .filter(button -> isOverlay())
                .action((client, button, value, action) -> {
                    if (action == ButtonState.PRESS && client.screen instanceof ItemSwapperUI ui) {
                        ui.onSecondaryClick();
                    }
                    return false;
                }).register();

        axis(category, "moveup", GLFW.GLFW_GAMEPAD_AXIS_RIGHT_Y, false, 0, -1);
        axis(category, "movedown", GLFW.GLFW_GAMEPAD_AXIS_RIGHT_Y, true, 0, 1);
        axis(category, "moveleft", GLFW.GLFW_GAMEPAD_AXIS_RIGHT_X, true, 1, 0);
        axis(category, "moveright", GLFW.GLFW_GAMEPAD_AXIS_RIGHT_X, false, -1, 0);
        ItemSwapperBase.LOGGER.info("MidnightControls: palette, secondary and four movement bindings registered");
    }

    private static boolean isOverlay() {
        return Minecraft.getInstance().screen instanceof ItemSwapperUI;
    }

    private static void axis(ButtonCategory category, String key, int axis, boolean positive, int x, int y) {
        new ButtonBinding.Builder("key.itemswapper." + key)
                .buttons(ButtonBinding.axisAsButton(axis, positive)).category(category)
                .filter(button -> isOverlay())
                .action((client, button, value, action) -> {
                    if (!button.isButtonDown() || !(client.screen instanceof ItemSwapperUI ui)) {
                        return false;
                    }
                    double speed = value * ConfigManager.getInstance().getConfig().controllerSpeed;
                    ui.handleInput(x * speed, y * speed);
                    return true;
                }).register();
    }
}
