package dev.tr7zw.itemswapper.packets;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.*;

public interface CustomPacketPayloadSupport extends CustomPacketPayload {

    public ResourceLocation id();

    public default Type<? extends CustomPacketPayload> type() {
        return new Type<CustomPacketPayload>(id());
    }

    public void write(FriendlyByteBuf paramFriendlyByteBuf);

}
