package dev.tr7zw.itemswapper.server;

import dev.tr7zw.itemswapper.config.ConfigManager;
import dev.tr7zw.itemswapper.packets.RefillItemPayload;
import dev.tr7zw.itemswapper.packets.StoreInShulkerPayload;
import dev.tr7zw.itemswapper.packets.SwapItemPayload;
import dev.tr7zw.itemswapper.util.ShulkerHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * NeoForge main-thread handlers. Only slot numbers cross the wire: all stack
 * counts and components come from the sender's current server inventory.
 */
public final class ServerItemHandler {
    private static boolean allowed(ServerPlayer player) {
        var config = ConfigManager.getInstance().getConfig();
        return !config.disableShulkers && !config.serverPreventModUsage
                && player.isAlive() && !player.isSpectator() && player.containerMenu == player.inventoryMenu
                && player.inventoryMenu.getCarried().isEmpty();
    }

    private static boolean inventorySlot(int slot) {
        return slot >= 0 && slot < Inventory.INVENTORY_SIZE;
    }

    public void swapItem(ServerPlayer player, SwapItemPayload payload) {
        transferShulkerSlot(player, payload.inventorySlot(), payload.slot(), false);
    }

    public void storeInShulker(ServerPlayer player, StoreInShulkerPayload payload) {
        transferShulkerSlot(player, payload.inventorySlot(), payload.slot(), true);
    }

    private void transferShulkerSlot(ServerPlayer player, int boxSlot, int contentSlot, boolean deposit) {
        if (!allowed(player) || !inventorySlot(boxSlot) || contentSlot < 0 || contentSlot >= 27) return;
        Inventory inventory = player.getInventory();
        if (!Inventory.isHotbarSlot(inventory.selected) || boxSlot == inventory.selected) return;
        ItemStack held = inventory.getSelected();
        if (!held.isEmpty() && (!held.canFitInsideContainerItems() || held.getCount() > held.getMaxStackSize())) return;
        ItemStack box = inventory.getItem(boxSlot);
        if (box.getCount() != 1) return;
        var content = ShulkerHelper.getItems(box);
        if (content == null || content.size() > 27 || contentSlot >= content.size()) return;
        ItemStack incoming = content.get(contentSlot);
        if (deposit) {
            if (held.isEmpty() || !incoming.isEmpty()) return;
        } else if (incoming.isEmpty() || incoming.getCount() > incoming.getMaxStackSize()) {
            return;
        }
        content.set(contentSlot, held);
        ShulkerHelper.setItem(box, content);
        inventory.setItem(inventory.selected, incoming);
        inventory.setChanged();
        player.inventoryMenu.broadcastChanges();
    }

    public void refillSlot(ServerPlayer player, RefillItemPayload payload) {
        if (!allowed(player) || !inventorySlot(payload.slot())) return;
        Inventory inventory = player.getInventory();
        ItemStack target = inventory.getItem(payload.slot());
        if (target.isEmpty() || !target.isStackable()) return;
        int initial = target.getCount();
        for (ItemStack box : inventory.items) {
            int space = target.getMaxStackSize() - target.getCount();
            if (space <= 0) break;
            if (box == target || box.getCount() != 1) continue;
            var content = ShulkerHelper.getItems(box);
            if (content == null || content.size() > 27) continue;
            int moved = 0;
            for (ItemStack stack : content) {
                if (!ItemStack.isSameItemSameComponents(stack, target)) continue;
                int amount = Math.min(space - moved, stack.getCount());
                stack.shrink(amount);
                moved += amount;
                if (moved == space) break;
            }
            if (moved > 0) {
                ShulkerHelper.setItem(box, content);
                target.grow(moved);
            }
        }
        if (target.getCount() != initial) {
            inventory.setChanged();
            player.inventoryMenu.broadcastChanges();
        }
    }
}
