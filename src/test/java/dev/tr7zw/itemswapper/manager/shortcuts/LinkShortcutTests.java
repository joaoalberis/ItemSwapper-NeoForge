package dev.tr7zw.itemswapper.manager.shortcuts;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import dev.tr7zw.itemswapper.manager.itemgroups.ItemEntry;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

class LinkShortcutTests {
    @BeforeAll
    static void setup() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void sparseAndEmptyPalettes() {
        ItemEntry[] sparse = {null, new ItemEntry(Items.AIR, null), new ItemEntry(Items.WHITE_DYE, null)};
        assertTrue(LinkShortcut.resolvePaletteIcon(null, Items.AIR, sparse).is(Items.WHITE_DYE));
        assertTrue(LinkShortcut.resolvePaletteIcon(null, Items.AIR, new ItemEntry[] {null}).isEmpty());
        assertTrue(LinkShortcut.resolvePaletteIcon(null, null, new ItemEntry[0]).isEmpty());
    }

    @Test
    void sparseAndEmptyLists() {
        Item[] sparse = {null, Items.AIR, Items.COMPASS};
        assertTrue(LinkShortcut.resolveListIcon(null, null, sparse).is(Items.COMPASS));
        assertTrue(LinkShortcut.resolveListIcon(null, null, new Item[] {null, Items.AIR}).isEmpty());
        assertTrue(LinkShortcut.resolveListIcon(null, null, new Item[0]).isEmpty());
    }

    @Test
    void explicitlyConfiguredIconsWinEvenWithoutItems() {
        assertTrue(LinkShortcut.resolvePaletteIcon(Items.PAPER, Items.COMPASS, new ItemEntry[0]).is(Items.PAPER));
        assertTrue(LinkShortcut.resolvePaletteIcon(null, Items.COMPASS, new ItemEntry[0]).is(Items.COMPASS));
        assertTrue(LinkShortcut.resolveListIcon(Items.PAPER, Items.COMPASS, new Item[0]).is(Items.PAPER));
        assertTrue(LinkShortcut.resolveListIcon(null, Items.COMPASS, new Item[0]).is(Items.COMPASS));
    }
}
