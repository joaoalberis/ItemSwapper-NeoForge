package dev.tr7zw.itemswapper.util;

import net.minecraft.resources.*;
import net.minecraft.world.item.ItemStack;

/**
 * Contains copies from NMSHelper, because NMSHelper pulls the Minecraft class,
 * which will crash on servers
 */
public class ServerUtil {

    public static boolean isSame(ItemStack a, ItemStack b) {

        return ItemStack.isSameItemSameComponents(a, b);
    }

    public static ResourceLocation getResourceLocation(String namespace, String path) {

        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }

    public static ResourceLocation getResourceLocation(String key) {

        return ResourceLocation.parse(key);
    }

}
