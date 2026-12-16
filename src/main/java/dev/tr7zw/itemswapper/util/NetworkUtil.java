package dev.tr7zw.itemswapper.util;

import dev.tr7zw.itemswapper.ItemSwapperSharedMod;
import dev.tr7zw.itemswapper.packets.RefillItemPayload;
import dev.tr7zw.itemswapper.packets.StoreInShulkerPayload;
import dev.tr7zw.itemswapper.packets.SwapItemPayload;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

public final class NetworkUtil {
    private NetworkUtil() {}

    public static void swapItem(int inventorySlot, int slot) {
        var connection = Minecraft.getInstance().getConnection();
        if (connection != null && ItemSwapperSharedMod.instance.areShulkersEnabled()
                && NetworkRegistry.hasChannel(connection, SwapItemPayload.ID)) {
            PacketDistributor.sendToServer(new SwapItemPayload(inventorySlot, slot));
        }
    }

    public static boolean canStoreInShulker() {
        var connection = Minecraft.getInstance().getConnection();
        return connection != null && ItemSwapperSharedMod.instance.areShulkersEnabled()
                && NetworkRegistry.hasChannel(connection, StoreInShulkerPayload.ID);
    }

    public static boolean storeInShulker(int inventorySlot, int slot) {
        if (!canStoreInShulker()) return false;
        PacketDistributor.sendToServer(new StoreInShulkerPayload(inventorySlot, slot));
        return true;
    }

    public static void refillItem(int targetSlot) {
        var connection = Minecraft.getInstance().getConnection();
        if (connection != null && ItemSwapperSharedMod.instance.isEnableRefill()
                && NetworkRegistry.hasChannel(connection, RefillItemPayload.ID)) {
            PacketDistributor.sendToServer(new RefillItemPayload(targetSlot));
        }
    }
}
