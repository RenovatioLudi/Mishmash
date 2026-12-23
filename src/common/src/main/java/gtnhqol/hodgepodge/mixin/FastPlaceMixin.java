package gtnhqol.hodgepodge.mixin;

import gtnhqol.hodgepodge.client.FastPlaceClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fast block placing, before the game counts down its use delay, where Hodgepodge runs it. */
@Mixin(Minecraft.class)
public abstract class FastPlaceMixin {

    @Shadow
    private int rightClickDelay;

    @Inject(method = "tick", at = @At("HEAD"))
    private void hodgepodge$fastPlace(CallbackInfo ci) {
        rightClickDelay = FastPlaceClient.tick((Minecraft) (Object) this, rightClickDelay);
    }
}
