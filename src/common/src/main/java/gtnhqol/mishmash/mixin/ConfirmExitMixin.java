package gtnhqol.mishmash.mixin;

import gtnhqol.mishmash.client.ConfirmExit;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The window's close button and "Quit Game" both end in stop(). */
@Mixin(Minecraft.class)
public abstract class ConfirmExitMixin {

    @Inject(method = "stop", at = @At("HEAD"), cancellable = true)
    private void mishmash$confirmExit(CallbackInfo ci) {
        if (ConfirmExit.intercept()) ci.cancel();
    }
}
