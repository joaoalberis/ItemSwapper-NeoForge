package dev.tr7zw.tests;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.objenesis.ObjenesisStd;

import dev.tr7zw.itemswapper.overlay.SwitchItemOverlay;
import dev.tr7zw.itemswapper.overlay.logic.GuiSelectionHandler;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;

/** Cursor handoff must also be safe in a pack with no controller mod installed. */
class VirtualCursorTests {
    @BeforeAll
    static void setup() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void rawCursorOverridesDeltasOnlyWhileAttached() {
        var overlay = new ObjenesisStd().newInstance(SwitchItemOverlay.class);
        var selection = new GuiSelectionHandler();
        selection.updateMousePosition(4, -4);
        selection.updateSelection(1, 2, overlay);
        assertEquals(1, selection.getCursorX());
        assertEquals(2, selection.getCursorY());

        overlay.registerVCursorHandler((x, y) -> {});
        selection.updateSelection(1, 2, overlay);
        assertEquals(4, selection.getCursorX());
        assertEquals(-4, selection.getCursorY());

        overlay.registerVCursorHandler(null);
        selection.updateSelection(-1, 2, overlay);
        assertEquals(3, selection.getCursorX());
        assertEquals(-2, selection.getCursorY());
    }

    @Test
    void teleportIsScopedToTheAttachedOverlay() {
        var objenesis = new ObjenesisStd();
        var first = objenesis.newInstance(SwitchItemOverlay.class);
        var second = objenesis.newInstance(SwitchItemOverlay.class);
        int[] position = new int[2];
        first.registerVCursorHandler((x, y) -> {
            position[0] = x;
            position[1] = y;
        });
        assertTrue(first.hasVCursorHandler());
        assertFalse(second.hasVCursorHandler());
        first.handleMouseTeleport(380, 240);
        second.handleMouseTeleport(600, 390);
        first.registerVCursorHandler(null);
        first.handleMouseTeleport(0, 0);
        assertArrayEquals(new int[] {380, 240}, position);
    }
}
