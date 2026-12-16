package dev.tr7zw.itemswapper.packets;

import dev.tr7zw.itemswapper.ItemSwapperBase;
import dev.tr7zw.itemswapper.util.ServerUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/** Explicitly store the held stack in a vacant shulker slot. Unlike swap, this must not take any item. */
public record StoreInShulkerPayload(int inventorySlot, int slot) implements CustomPacketPayloadSupport {
    public static final ResourceLocation ID = ServerUtil.getResourceLocation(ItemSwapperBase.MODID, "store_in_shulker");

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeInt(inventorySlot);
        buffer.writeInt(slot);
    }

    public StoreInShulkerPayload(FriendlyByteBuf buffer) {
        this(buffer.readInt(), buffer.readInt());
    }
}
