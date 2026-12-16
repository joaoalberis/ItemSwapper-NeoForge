package dev.tr7zw.itemswapper.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.tr7zw.itemswapper.ItemSwapperSharedMod;
import dev.tr7zw.itemswapper.config.ConfigManager;
import dev.tr7zw.itemswapper.config.PickBlockMode;
import dev.tr7zw.itemswapper.manager.itemgroups.ItemList;
import dev.tr7zw.itemswapper.util.ItemUtil;
import fi.dy.masa.litematica.materials.MaterialCache;
import fi.dy.masa.litematica.util.RayTraceUtils;
import fi.dy.masa.litematica.util.WorldUtils;
import fi.dy.masa.litematica.world.SchematicWorldHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** The target is provided by Forgematica on NeoForge. Absent on stock clients. */
@Mixin(value = WorldUtils.class, remap = false)
public abstract class LitematicaMixin {
    @Inject(method = "doSchematicWorldPickBlock(ZLnet/minecraft/client/Minecraft;)Z",
            at = @At("HEAD"), cancellable = true, require = 0)
    private static void itemswapper$pickSchematic(boolean closest, Minecraft mc, CallbackInfoReturnable<Boolean> ci) {
        if (mc.player == null || mc.level == null || ItemSwapperSharedMod.instance.isModDisabled()) {
            return;
        }
        PickBlockMode mode = ConfigManager.getInstance().getConfig().pickblockOnToolsWeapons;
        if (mode != PickBlockMode.ALLOW) {
            ItemList list = ItemSwapperSharedMod.instance.getItemGroupManager()
                    .getList(mc.player.getMainHandItem().getItem());
            if (list != null && (list.getId().equals(ResourceLocation.fromNamespaceAndPath("itemswapper", "v2/weapons"))
                    || list.getId().equals(ResourceLocation.fromNamespaceAndPath("itemswapper", "v2/tools")))) {
                if (mode == PickBlockMode.PREVENT_ON_TOOL) {
                    ci.setReturnValue(true);
                }
                return;
            }
        }

        // Match the upstream near-hit override. Leave all other rays to the host mod.
        BlockPos pos = RayTraceUtils.getSchematicWorldTraceIfClosest(mc.level, mc.player, 6);
        Level schematic = SchematicWorldHandler.getSchematicWorld();
        if (pos != null && schematic != null) {
            ItemStack stack = MaterialCache.getInstance().getRequiredBuildItemForState(
                    schematic.getBlockState(pos), schematic, pos);
            ItemUtil.grabItem(stack.getItem(), false);
            ci.setReturnValue(true);
        }
    }
}
