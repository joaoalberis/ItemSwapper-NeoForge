package dev.tr7zw.itemswapper.gametest;

import com.mojang.authlib.GameProfile;
import dev.tr7zw.itemswapper.config.ConfigManager;
import dev.tr7zw.itemswapper.packets.RefillItemPayload;
import dev.tr7zw.itemswapper.packets.StoreInShulkerPayload;
import dev.tr7zw.itemswapper.packets.SwapItemPayload;
import dev.tr7zw.itemswapper.server.ServerItemHandler;
import dev.tr7zw.itemswapper.util.ShulkerHelper;
import io.netty.buffer.Unpooled;
import java.util.UUID;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("itemswapper")
@PrefixGameTestTemplate(false)
public final class ItemSwapperTests {
    private static final ServerItemHandler HANDLER = new ServerItemHandler();

    private static FakePlayer fixture(GameTestHelper test) {
        var user = new FakePlayer(test.getLevel(), new GameProfile(UUID.randomUUID(), "SwapperTest"));
        user.getInventory().selected = 4;
        user.getInventory().setItem(4, new ItemStack(Items.STONE, 15));
        user.getInventory().setItem(9, box(new ItemStack(Items.SPRUCE_PLANKS, 22)));
        return user;
    }

    private static ItemStack box(ItemStack entry) {
        var item = new ItemStack(Items.BLUE_SHULKER_BOX);
        var contents = NonNullList.withSize(27, ItemStack.EMPTY);
        contents.set(26, entry);
        ShulkerHelper.setItem(item, contents);
        return item;
    }

    private static ItemStack inside(FakePlayer player, int slot) {
        var items = ShulkerHelper.getItems(player.getInventory().getItem(slot));
        return items.size() <= 26 ? ItemStack.EMPTY : items.get(26);
    }

    @GameTest(template = "test_cell")
    public static void ordinarySwap(GameTestHelper t) {
        var p = fixture(t);
        p.getInventory().setItem(35, new ItemStack(Items.BRICKS, 9));
        p.inventoryMenu.clicked(35, 4, ClickType.SWAP, p);
        t.assertTrue(p.getMainHandItem().is(Items.BRICKS) && p.getMainHandItem().getCount() == 9, "Held");
        t.assertTrue(p.getInventory().getItem(35).is(Items.STONE) && p.getInventory().getItem(35).getCount() == 15, "Stored");
        t.succeed();
    }

    @GameTest(template = "test_cell")
    public static void shulkerRoundTrip(GameTestHelper t) {
        var p = fixture(t);
        p.getMainHandItem().set(DataComponents.CUSTOM_NAME, Component.literal("QA"));
        var before = p.getMainHandItem().copy();
        var other = inside(p, 9);
        var packet = new SwapItemPayload(9, 26);
        HANDLER.swapItem(p, packet);
        t.assertTrue(ItemStack.matches(p.getMainHandItem(), other) && ItemStack.matches(inside(p, 9), before), "First swap");
        HANDLER.swapItem(p, packet);
        t.assertTrue(ItemStack.matches(p.getMainHandItem(), before) && ItemStack.matches(inside(p, 9), other), "Round trip");
        t.succeed();
    }

    @GameTest(template = "test_cell")
    public static void emptyHand(GameTestHelper t) {
        var p = fixture(t);
        p.getInventory().setItem(4, ItemStack.EMPTY);
        HANDLER.swapItem(p, new SwapItemPayload(9, 26));
        t.assertTrue(p.getMainHandItem().getCount() == 22 && inside(p, 9).isEmpty(), "Empty hand move");
        t.succeed();
    }

    @GameTest(template = "test_cell")
    public static void clearSlotIntoShulkerWithFullInventory(GameTestHelper t) {
        var p = fixture(t);
        var inventory = p.getInventory();
        for (int i = 9; i < Inventory.INVENTORY_SIZE; i++) {
            if (i != 9) inventory.setItem(i, new ItemStack(Items.DIRT, 64));
        }
        p.getMainHandItem().set(DataComponents.CUSTOM_NAME, Component.literal("QA clear slot"));
        var expected = p.getMainHandItem().copy();
        var storedBefore = inside(p, 9).copy();

        // Same two indices, distinct intent: stale retrieval remains a no-op.
        HANDLER.swapItem(p, new SwapItemPayload(9, 0));
        t.assertTrue(ItemStack.matches(p.getMainHandItem(), expected), "Cannot withdraw from a vacant slot");
        HANDLER.storeInShulker(p, new StoreInShulkerPayload(9, 0));
        var contents = ShulkerHelper.getItems(inventory.getItem(9));
        t.assertTrue(p.getMainHandItem().isEmpty() && ItemStack.matches(contents.get(0), expected),
                "Clear Slot preserves the whole held stack and its components");
        t.assertTrue(ItemStack.matches(contents.get(26), storedBefore), "Existing shulker stack is preserved");

        // Repeat with a new held item: the now-occupied destination cannot be overwritten or taken.
        inventory.setItem(4, new ItemStack(Items.IRON_INGOT, 6));
        HANDLER.storeInShulker(p, new StoreInShulkerPayload(9, 0));
        t.assertTrue(ItemStack.matches(ShulkerHelper.getItems(inventory.getItem(9)).get(0), expected)
                && p.getMainHandItem().is(Items.IRON_INGOT) && p.getMainHandItem().getCount() == 6,
                "Stale deposit cannot replace an occupied slot");
        t.succeed();
    }

    @GameTest(template = "test_cell")
    public static void blockedShulkerDeposits(GameTestHelper t) {
        var p = fixture(t);
        var inventory = p.getInventory();
        var before = inventory.getItem(9).copy();
        inventory.setItem(4, new ItemStack(Items.RED_SHULKER_BOX));
        HANDLER.storeInShulker(p, new StoreInShulkerPayload(9, 0));
        t.assertTrue(p.getMainHandItem().is(Items.RED_SHULKER_BOX), "No nested boxes");
        inventory.setItem(4, ItemStack.EMPTY);
        HANDLER.storeInShulker(p, new StoreInShulkerPayload(9, 1));
        t.assertTrue(p.getMainHandItem().isEmpty(), "No changes with empty hand");

        inventory.setItem(4, new ItemStack(Items.STONE, 15));
        for (var request : new StoreInShulkerPayload[]{
                new StoreInShulkerPayload(-1, 0), new StoreInShulkerPayload(40, 0),
                new StoreInShulkerPayload(4, 0), new StoreInShulkerPayload(9, -1),
                new StoreInShulkerPayload(9, 26), new StoreInShulkerPayload(9, 27)}) {
            HANDLER.storeInShulker(p, request);
        }
        t.assertTrue(ItemStack.matches(inventory.getItem(9), before)
                && p.getMainHandItem().is(Items.STONE) && p.getMainHandItem().getCount() == 15,
                "Invalid requests and occupied destinations leave inventories unchanged");
        t.succeed();
    }

    @GameTest(template = "test_cell")
    public static void noNestedBoxes(GameTestHelper t) {
        var p = fixture(t);
        p.getInventory().setItem(4, new ItemStack(Items.RED_SHULKER_BOX));
        HANDLER.swapItem(p, new SwapItemPayload(9, 26));
        t.assertTrue(p.getMainHandItem().is(Items.RED_SHULKER_BOX) && inside(p, 9).getCount() == 22, "No nesting");
        t.succeed();
    }

    @GameTest(template = "test_cell")
    public static void invalidOrStaleSlots(GameTestHelper t) {
        var p = fixture(t);
        var held = p.getMainHandItem().copy();
        for (int bad : new int[]{-1, 36, 40, 1000}) {
            HANDLER.swapItem(p, new SwapItemPayload(bad, 26));
            HANDLER.refillSlot(p, new RefillItemPayload(bad));
        }
        for (int bad : new int[]{-1, 0, 27, 128}) HANDLER.swapItem(p, new SwapItemPayload(9, bad));
        t.assertTrue(ItemStack.matches(held, p.getMainHandItem()) && inside(p, 9).getCount() == 22, "Invalid slot");
        p.getInventory().setItem(9, new ItemStack(Items.DIRT, 7));
        HANDLER.swapItem(p, new SwapItemPayload(9, 26));
        t.assertTrue(ItemStack.matches(held, p.getMainHandItem()) && p.getInventory().getItem(9).getCount() == 7, "Stale slot");
        t.succeed();
    }

    @GameTest(template = "test_cell")
    public static void twoPlayerIsolation(GameTestHelper t) {
        var a = fixture(t);
        var b = fixture(t);
        HANDLER.swapItem(a, new SwapItemPayload(9, 26));
        t.assertTrue(a.getMainHandItem().getCount() == 22 && b.getMainHandItem().getCount() == 15, "Per player");
        t.assertTrue(inside(a, 9).getCount() == 15 && inside(b, 9).getCount() == 22, "Per container");
        t.succeed();
    }

    @GameTest(template = "test_cell")
    public static void refillAcrossBoxes(GameTestHelper t) {
        var p = fixture(t);
        p.getInventory().setItem(10, box(new ItemStack(Items.STONE, 10)));
        p.getInventory().setItem(35, box(new ItemStack(Items.STONE, 45)));
        HANDLER.refillSlot(p, new RefillItemPayload(4));
        HANDLER.refillSlot(p, new RefillItemPayload(4));
        t.assertTrue(p.getMainHandItem().getCount() == 64 && inside(p, 10).isEmpty() && inside(p, 35).getCount() == 6,
                "Conservation and cap");
        t.assertTrue(inside(p, 9).getCount() == 22, "Wrong material");
        t.succeed();
    }

    @GameTest(template = "test_cell")
    public static void noMixOfComponents(GameTestHelper t) {
        var p = fixture(t);
        p.getMainHandItem().set(DataComponents.CUSTOM_NAME, Component.literal("QA"));
        p.getInventory().setItem(9, box(new ItemStack(Items.STONE, 14)));
        HANDLER.refillSlot(p, new RefillItemPayload(4));
        t.assertTrue(p.getMainHandItem().getCount() == 15 && inside(p, 9).getCount() == 14, "Named items differ");
        t.succeed();
    }

    @GameTest(template = "test_cell")
    public static void serverPolicy(GameTestHelper t) {
        var p = fixture(t);
        var config = ConfigManager.getInstance().getConfig();
        boolean disabled = config.disableShulkers;
        boolean denied = config.serverPreventModUsage;
        try {
            config.disableShulkers = true;
            HANDLER.swapItem(p, new SwapItemPayload(9, 26));
            HANDLER.storeInShulker(p, new StoreInShulkerPayload(9, 0));
            t.assertTrue(p.getMainHandItem().getCount() == 15, "Shulkers disabled");
            config.disableShulkers = false;
            config.serverPreventModUsage = true;
            HANDLER.swapItem(p, new SwapItemPayload(9, 26));
            HANDLER.storeInShulker(p, new StoreInShulkerPayload(9, 0));
            t.assertTrue(p.getMainHandItem().getCount() == 15, "Server disallows mod");
            config.serverPreventModUsage = false;
            HANDLER.storeInShulker(p, new StoreInShulkerPayload(9, 0));
            t.assertTrue(p.getMainHandItem().isEmpty(), "Enabling shulkers restores operations immediately");
        } finally {
            config.disableShulkers = disabled;
            config.serverPreventModUsage = denied;
        }
        t.succeed();
    }

    @GameTest(template = "test_cell")
    public static void payloadCodec(GameTestHelper t) {
        var buf = new FriendlyByteBuf(Unpooled.buffer());
        try {
            var swap = new SwapItemPayload(35, 26);
            var refill = new RefillItemPayload(4);
            var deposit = new StoreInShulkerPayload(35, 0);
            swap.write(buf);
            refill.write(buf);
            deposit.write(buf);
            t.assertTrue(swap.equals(new SwapItemPayload(buf)) && refill.equals(new RefillItemPayload(buf))
                    && deposit.equals(new StoreInShulkerPayload(buf))
                    && !buf.isReadable(), "Wire format");
        } finally {
            buf.release();
        }
        t.succeed();
    }
}
