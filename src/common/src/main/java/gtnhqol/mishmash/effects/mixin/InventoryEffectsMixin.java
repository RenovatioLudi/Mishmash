package gtnhqol.mishmash.effects.mixin;

import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.effects.client.StatusList;
//#if <=1.21.1
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
//#else
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The effect list beside the inventory, which the original turns off by default. */
//#if <=1.21.1
@Mixin(EffectRenderingInventoryScreen.class)
//#else
@Mixin(EffectsInInventory.class)
//#endif
public class InventoryEffectsMixin {

    //#if <=1.21.1
    @Inject(method = "renderEffects", at = @At("HEAD"), cancellable = true)
    //#else
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    //#endif
    private void mishmash$hideForList(CallbackInfo ci) {
        if (StatusList.on() && Mishmash.settings.statusListHidesInventoryEffects) ci.cancel();
    }
}
