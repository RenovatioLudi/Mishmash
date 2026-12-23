package gtnhqol.mishmash.usekeys.mixin;

import gtnhqol.mishmash.usekeys.UseKeys;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The game lets go of an item as soon as the use key is up. Not while an aid is eating or drinking. */
@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {

    @Inject(method = "releaseUsingItem", at = @At("HEAD"), cancellable = true)
    private void mishmash$keepUsing(CallbackInfo ci) {
        if (UseKeys.keepUsing()) ci.cancel();
    }
}
