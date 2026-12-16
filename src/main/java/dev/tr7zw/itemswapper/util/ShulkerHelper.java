package dev.tr7zw.itemswapper.util;

import java.util.Set;

import com.google.common.collect.Sets;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ShulkerHelper {

    private static Set<Item> shulkers = Sets.newHashSet(Items.SHULKER_BOX, Items.BLACK_SHULKER_BOX,
            Items.BLUE_SHULKER_BOX, Items.BROWN_SHULKER_BOX, Items.CYAN_SHULKER_BOX, Items.GRAY_SHULKER_BOX,
            Items.GREEN_SHULKER_BOX, Items.LIGHT_BLUE_SHULKER_BOX, Items.LIGHT_GRAY_SHULKER_BOX, Items.LIME_SHULKER_BOX,
            Items.MAGENTA_SHULKER_BOX, Items.ORANGE_SHULKER_BOX, Items.PINK_SHULKER_BOX, Items.PURPLE_SHULKER_BOX,
            Items.RED_SHULKER_BOX, Items.WHITE_SHULKER_BOX, Items.YELLOW_SHULKER_BOX);

    public static NonNullList<ItemStack> getItems(ItemStack shulker) {
        if (!shulkers.contains(shulker.getItem())) {
            return null;
        }

        if (shulker.has(net.minecraft.core.component.DataComponents.CONTAINER)) {
            NonNullList<ItemStack> list = NonNullList.create();

            list.addAll(shulker.get(net.minecraft.core.component.DataComponents.CONTAINER).stream().toList());
            return list;
        }
        return null;
    }

    public static void setItem(ItemStack shulker, NonNullList<ItemStack> items) {

        shulker.set(net.minecraft.core.component.DataComponents.CONTAINER,
                net.minecraft.world.item.component.ItemContainerContents.fromItems(items));
    }

    public static boolean isShulker(Item item) {
        return shulkers.contains(item);
    }

}
