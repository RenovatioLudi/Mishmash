package gtnhqol.mishmash.f3.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import gtnhqol.mishmash.f3.legacy.Overlays;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.debug.DebugRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugRenderer.class)
public abstract class WorldOverlaysMixin {

    @Inject(method = "render", at = @At("RETURN"))
    private void mishmash$overlays(PoseStack pose, MultiBufferSource.BufferSource buffers, double x, double y,
            double z, CallbackInfo ci) {
        Overlays.render((DebugRenderer) (Object) this, pose, buffers, x, y, z);
    }
}
