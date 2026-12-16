package dev.tr7zw.itemswapper.manager.shortcuts;

import dev.tr7zw.itemswapper.ItemSwapperSharedMod;
import dev.tr7zw.itemswapper.manager.ItemGroupManager;
import dev.tr7zw.itemswapper.manager.ItemGroupManager.ItemGroupPage;
import dev.tr7zw.itemswapper.manager.ItemGroupManager.ListPage;
import dev.tr7zw.itemswapper.manager.ItemGroupManager.NoPage;
import dev.tr7zw.itemswapper.manager.ItemGroupManager.Page;
import dev.tr7zw.itemswapper.manager.itemgroups.Icon;
import dev.tr7zw.itemswapper.manager.itemgroups.ItemEntry;
import dev.tr7zw.itemswapper.manager.itemgroups.Shortcut;
import dev.tr7zw.itemswapper.manager.itemgroups.Icon.ItemIcon;
import dev.tr7zw.itemswapper.manager.itemgroups.Icon.LinkIcon;
import dev.tr7zw.itemswapper.overlay.SwitchItemOverlay;
import dev.tr7zw.transition.mc.ComponentProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class LinkShortcut implements Shortcut {

    private final ItemGroupManager manager = ItemSwapperSharedMod.instance.getItemGroupManager();
    private final ResourceLocation nextId;
    private final Component displayName;
    private final Item displayIcon;

    public LinkShortcut(ResourceLocation nextId) {
        this.nextId = nextId;
        this.displayName = null;
        this.displayIcon = null;
    }

    public LinkShortcut(ResourceLocation nextId, Component displayName, Item icon) {
        this.nextId = nextId;
        this.displayName = displayName;
        this.displayIcon = icon;
    }

    @Override
    public Icon getIcon() {
        Page page = manager.getPage(nextId);
        if (page instanceof ItemGroupPage group) {
            Component name = null;
            if (displayName != null) {
                name = displayName;
            } else if (group.group().getDisplayName() != null) {
                name = group.group().getDisplayName();
            }
            ItemStack icon = resolvePaletteIcon(displayIcon, group.group().getIcon(), group.group().getItems());
            return new LinkIcon(icon, name, nextId);
        } else if (page instanceof ListPage list) {
            Component name = null;
            if (displayName != null) {
                name = displayName;
            } else if (list.items().getDisplayName() != null) {
                name = list.items().getDisplayName();
            }
            ItemStack icon = resolveListIcon(displayIcon, list.items().getIcon(), list.items().getItems());
            return new LinkIcon(icon, name, nextId);
        }
        return new ItemIcon(Items.AIR.getDefaultInstance(), ComponentProvider.empty());
    }

    private static boolean hasIcon(Item item) {
        return item != null && item != Items.AIR;
    }

    static ItemStack resolvePaletteIcon(Item override, Item configured, ItemEntry[] entries) {
        if (hasIcon(override)) return override.getDefaultInstance();
        if (hasIcon(configured)) return configured.getDefaultInstance();
        for (ItemEntry entry : entries) {
            if (entry != null && hasIcon(entry.getItem())) return entry.getItem().getDefaultInstance();
        }
        return ItemStack.EMPTY;
    }

    static ItemStack resolveListIcon(Item override, Item configured, Item[] entries) {
        if (hasIcon(override)) return override.getDefaultInstance();
        if (hasIcon(configured)) return configured.getDefaultInstance();
        for (Item item : entries) {
            if (hasIcon(item)) return item.getDefaultInstance();
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean invoke(SwitchItemOverlay overlay, ActionType action, int xOffset, int yOffset) {
        if (overlay.openPage(manager.getPage(nextId))) {
            overlay.selectIcon("link|" + nextId.toString(), xOffset, yOffset);
        }
        return true;
    }

    @Override
    public boolean isVisible() {
        Page page = manager.getPage(nextId);
        return page != null && !(page instanceof NoPage);
    }

    @Override
    public String getSelector() {
        return "link|" + nextId.toString();
    }

}
