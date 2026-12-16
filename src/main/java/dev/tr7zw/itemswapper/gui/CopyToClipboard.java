package dev.tr7zw.itemswapper.gui;

import static dev.tr7zw.itemswapper.util.ItemUtil.itemstackToSingleItem;
import static dev.tr7zw.transition.mc.GeneralUtil.getResourceLocation;

import java.util.Arrays;
import java.util.List;

import org.jetbrains.annotations.NotNull;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import dev.tr7zw.trender.gui.client.RenderContext;
import dev.tr7zw.itemswapper.ItemSwapperBase;
import dev.tr7zw.transition.mc.ComponentProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;

import net.minecraft.resources.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

import net.minecraft.client.gui.components.Button;

public class CopyToClipboard extends Button {

    private static final ResourceLocation texture = getResourceLocation(ItemSwapperBase.MODID, "textures/gui/button.png");

    private static final int TEXTURE_WIDTH = 10;
    private static final int TEXTURE_HEIGHT = 18;
    private static final int BUTTON_WIDTH = 10;
    private static final int BUTTON_HEIGHT = 9;

    public CopyToClipboard(Screen screen, int i, int j) {
        super(i, j, BUTTON_WIDTH, BUTTON_HEIGHT, ComponentProvider.translatable("text.itemswapper.button.copyToClipboard.tooltip"),
                button -> copyPalette(), DEFAULT_NARRATION);
    }

    private static void copyPalette() {
        if (Minecraft.getInstance().player == null) {
            return;
        }

        int limit = 25;
        Item[] items = Minecraft.getInstance().player.containerMenu.getItems().stream().map(ItemStack::getItem)
                .limit(limit).toList().toArray(new Item[0]);

        items = itemstackToSingleItem(items);

        String json = arrayToJson(items);

        Minecraft.getInstance().keyboardHandler.setClipboard(json);

        //        instance.player
        //                .sendSystemMessage(ComponentProvider.translatable("text.itemswapper.button.copyToClipboard.success"));

    }

    @Override

        public void renderWidget(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float deltaTicks) {
        RenderContext renderContext = new RenderContext(graphics);
           //        RenderSystem.enableDepthTest();
           //        RenderSystem.enableBlend();
           // FIXME: Cursed and broken, but doesn't scale everything anymore
        renderContext.blit(texture, this.getX(), this.getY(), 0, this.isHovered ? 9 : 0, BUTTON_WIDTH, BUTTON_HEIGHT,
                TEXTURE_WIDTH, TEXTURE_HEIGHT);
        this.renderToolTip(renderContext, mouseX, mouseY);
    }

    public void renderToolTip(@NotNull RenderContext renderContext, int i, int j) {
        if (this.isHovered && Minecraft.getInstance().screen != null) {
            renderContext.renderTooltip(Minecraft.getInstance().font,
                    ComponentProvider.translatable("text.itemswapper.button.copyToClipboard.tooltip"), i, j);
        }
    }

    private static String arrayToJson(Item[] itemArray) {
        List<String> names = Arrays.stream(itemArray).map(is -> BuiltInRegistries.ITEM.getKey(is).toString()).toList();
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        return gson.toJson(names);
    }
}
