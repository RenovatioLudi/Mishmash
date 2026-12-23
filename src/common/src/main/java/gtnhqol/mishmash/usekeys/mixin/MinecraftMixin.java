package gtnhqol.mishmash.usekeys.mixin;

import gtnhqol.mishmash.usekeys.UseKeys;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Torch Aid has to put the torch in hand before the game handles the right click. */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Inject(method = "startUseItem", at = @At("HEAD"))
    private void mishmash$beforeUse(CallbackInfo ci) {
        UseKeys.onStartUse();
    }
}
