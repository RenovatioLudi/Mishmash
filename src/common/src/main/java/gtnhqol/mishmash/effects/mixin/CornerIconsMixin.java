package gtnhqol.mishmash.effects.mixin;

import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.effects.client.StatusList;
//#if <=26.1.2
import net.minecraft.client.gui.Gui;
//#else
import net.minecraft.client.gui.Hud;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Vanilla's effect icons in the top right corner, which the list replaces. 1.7.10 had none. */
//#if <=26.1.2
@Mixin(Gui.class)
//#else
@Mixin(Hud.class)
//#endif
public class CornerIconsMixin {

    //#if <=1.21.1
    @Inject(method = "renderEffects", at = @At("HEAD"), cancellable = true)
    //#else
    @Inject(method = "extractEffects", at = @At("HEAD"), cancellable = true)
    //#endif
    private void mishmash$hideForList(CallbackInfo ci) {
        if (StatusList.on() && Mishmash.settings.statusListHidesVanillaIcons) ci.cancel();
    }
}
