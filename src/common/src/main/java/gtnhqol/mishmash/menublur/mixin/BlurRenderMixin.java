package gtnhqol.mishmash.menublur.mixin;

import gtnhqol.mishmash.menublur.MenuBlur;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class BlurRenderMixin {

    // the first depth clear comes right after the world and before the HUD
    @Inject(method = "render", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/systems/RenderSystem;clear(IZ)V", ordinal = 0))
    private void mishmash$blur(float partialTick, long nanoTime, boolean renderLevel, CallbackInfo ci) {
        MenuBlur.render(partialTick);
    }
}
