package dev.tr7zw.itemswapper.mixin;

import java.util.List;
import net.minecraft.client.Options;
import net.minecraft.server.packs.repository.PackRepository;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** NeoForge built-in packs are either required or disabled initially. Select this
 * optional pack once per profile, then leave its selection and order to vanilla. */
@Mixin(Options.class)
public class DefaultPackOptionsMixin {
    @Unique
    private static final String itemswapper$defaultPackId = "mod/itemswapper:resourcepacks/default";

    @Shadow
    public List<String> resourcePacks;

    @Unique
    private boolean itemswapper$defaultPackSelectionInitialized;

    @Inject(method = "processOptions", at = @At("TAIL"))
    private void itemswapper$saveDefaultPackSelection(Options.FieldAccess fields, CallbackInfo ci) {
        itemswapper$defaultPackSelectionInitialized = fields.process("itemswapperDefaultPackSelectionInitialized",
                itemswapper$defaultPackSelectionInitialized);
    }

    @Inject(method = "loadSelectedResourcePacks", at = @At("HEAD"))
    private void itemswapper$selectDefaultPackOnce(PackRepository repository, CallbackInfo ci) {
        if (itemswapper$defaultPackSelectionInitialized || !repository.isAvailable(itemswapper$defaultPackId)) return;
        if (!resourcePacks.contains(itemswapper$defaultPackId)) {
            resourcePacks.add(0, itemswapper$defaultPackId);
        }
        itemswapper$defaultPackSelectionInitialized = true;
    }
}
