package dev.tr7zw.itemswapper.provider;

import java.util.Optional;

import dev.tr7zw.itemswapper.api.client.NameProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.JukeboxPlayable;
import net.minecraft.world.item.JukeboxSong;

public class RecordNameProvider implements NameProvider {

    @Override
    public boolean isProvider(ItemStack item) {

        return item.getComponents().has(DataComponents.JUKEBOX_PLAYABLE);
    }

    @Override
    public Component getDisplayName(ItemStack item) {

        return dev.tr7zw.transition.mc.ComponentProvider.translatable(item.getItem().getDescriptionId() + ".desc");
    }

}
