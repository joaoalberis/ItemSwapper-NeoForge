package dev.tr7zw.itemswapper.compat;

import org.joml.Vector2d;

import dev.isxander.controlify.api.vmousesnapping.SnapPoint;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.screenop.ScreenProcessor;
import dev.isxander.controlify.screenop.ScreenProcessorProvider;
import dev.isxander.controlify.virtualmouse.VirtualMouseBehaviour;
import dev.isxander.controlify.virtualmouse.VirtualMouseHandler;
import dev.tr7zw.itemswapper.ItemSwapperBase;
import dev.tr7zw.itemswapper.overlay.ItemListOverlay;
import dev.tr7zw.itemswapper.overlay.ItemSwapperUIAbstractInput;
import dev.tr7zw.itemswapper.overlay.SwitchItemOverlay;

/** NeoForge counterpart of the Fabric Controlify entrypoint. Loaded only with Controlify. */
public final class ControlifySupport {
    private ControlifySupport() {}

    public static void register() {
        ScreenProcessorProvider.registerProvider(SwitchItemOverlay.class, Processor::new);
        ScreenProcessorProvider.registerProvider(ItemListOverlay.class, Processor::new);
        ItemSwapperBase.LOGGER.info("Controlify: palette and list virtual mouse processors registered");
    }

    private static final class Processor<T extends ItemSwapperUIAbstractInput> extends ScreenProcessor<T> {
        private SnapPoint target;

        Processor(T screen) {
            super(screen);
        }

        @Override
        protected void handleScreenVMouse(ControllerEntity controller, VirtualMouseHandler mouse) {
            super.handleScreenVMouse(controller, mouse);
            screen.registerVCursorHandler((x, y) -> target = new SnapPoint(x, y, 1));
            if (target != null) {
                mouse.snapToPoint(target, new Vector2d(1));
                target = null;
            }
        }

        @Override
        public void onVirtualMouseToggled(boolean enabled) {
            super.onVirtualMouseToggled(enabled);
            if (!enabled) {
                screen.registerVCursorHandler(null);
                target = null;
            }
        }

        @Override
        public VirtualMouseBehaviour virtualMouseBehaviour() {
            return VirtualMouseBehaviour.ENABLED;
        }
    }
}
