package dev.tr7zw.itemswapper.provider;

import java.util.Set;

import com.google.common.collect.Sets;

import dev.tr7zw.itemswapper.api.client.NameProvider;
import dev.tr7zw.transition.mc.ComponentProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class PotionNameProvider implements NameProvider {

    private static Set<Item> potions = Sets.newHashSet(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION,
            Items.TIPPED_ARROW);

    @Override
    public boolean isProvider(ItemStack item) {
        return potions.contains(item.getItem());
    }

    @Override
    public Component getDisplayName(ItemStack item) {

        net.minecraft.world.item.alchemy.PotionContents potionContents = item
                .get(net.minecraft.core.component.DataComponents.POTION_CONTENTS);
        if (potionContents != null && potionContents.getAllEffects().iterator().hasNext()) {
            MutableComponent effects = ComponentProvider.empty();
            boolean b = false;
            for (MobEffectInstance mobEffectInstance : potionContents.getAllEffects()) {
                if (!b) {
                    b = true;
                } else {
                    effects.append(", ");
                }
                effects.append(Component.translatable(mobEffectInstance.getDescriptionId()));
                if (mobEffectInstance.getAmplifier() > 0) {
                    effects.append(Component.literal(" "));
                    effects.append(Component.translatable("potion.potency." + mobEffectInstance.getAmplifier()));
                }

                if (!mobEffectInstance.endsWithin(20)) {
                    effects = Component.translatable("potion.withDuration",
                            new Object[] { effects, MobEffectUtil.formatDuration(mobEffectInstance, 1, 20) });
                }
            }
            return effects;
        }
        return item.getHoverName();
    }

}
