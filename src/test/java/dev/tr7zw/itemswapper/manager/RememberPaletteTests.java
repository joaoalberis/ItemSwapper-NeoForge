package dev.tr7zw.itemswapper.manager;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import dev.tr7zw.itemswapper.manager.itemgroups.ItemEntry;
import dev.tr7zw.itemswapper.manager.itemgroups.ItemGroup;
import net.minecraft.SharedConstants;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.Items;

class RememberPaletteTests {
    @BeforeAll
    static void setup() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void remembersOnlyWhileEnabledAndFallsBackAfterReload() {
        var manager = new ItemGroupManager();
        var primary = palette("primary", 0);
        var last = palette("last", 50);
        manager.registerItemGroup(primary);
        manager.registerItemGroup(last);
        assertSame(primary, manager.getItemPage(Items.OAK_PLANKS, true));
        manager.setLastPickedItem(Items.OAK_PLANKS, last);
        assertSame(last, manager.getItemPage(Items.OAK_PLANKS, true));
        assertSame(primary, manager.getItemPage(Items.OAK_PLANKS, false));
        assertNull(manager.getItemPage(Items.BARRIER, false));
        manager.reset();
        manager.registerItemGroup(primary);
        assertSame(primary, manager.getItemPage(Items.OAK_PLANKS, true));
    }

    private static ItemGroup palette(String id, int priority) {
        return ItemGroup.builder().withId(ResourceLocation.fromNamespaceAndPath("itemswapper", id))
                .withPriority(priority).withItems(new ItemEntry[]{new ItemEntry(Items.OAK_PLANKS, null)}).build();
    }
}
