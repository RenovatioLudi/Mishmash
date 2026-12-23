package gtnhqol.mishmash.f3.mixin;

import gtnhqol.mishmash.f3.F3;
import gtnhqol.mishmash.f3.legacy.DebugOptionsScreen;
import gtnhqol.mishmash.f3.legacy.EntryId;
import gtnhqol.mishmash.f3.legacy.Overlays;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** F3 + F6 opens the list; F3 + B and F3 + G keep their entries in step. */
@Mixin(KeyboardHandler.class)
public abstract class DebugKeysMixin {

    @Shadow @Final private Minecraft minecraft;

    @Inject(method = "handleDebugKeys", at = @At("HEAD"), cancellable = true)
    private void mishmash$options(int key, CallbackInfoReturnable<Boolean> cir) {
        // 295 is GLFW's F6
        if (key != 295 || !F3.panelsOn() || minecraft.player == null) return;
        minecraft.setScreen(minecraft.screen instanceof DebugOptionsScreen ? null : new DebugOptionsScreen());
        cir.setReturnValue(true);
    }

    @Inject(method = "handleDebugKeys", at = @At("RETURN"))
    private void mishmash$follow(int key, CallbackInfoReturnable<Boolean> cir) {
        if (!F3.panelsOn() || minecraft.player == null || !cir.getReturnValue()) return;
        if (key == 'B') {
            Overlays.follow(EntryId.ENTITY_HITBOXES, minecraft.getEntityRenderDispatcher().shouldRenderHitBoxes());
        } else if (key == 'G') {
            Overlays.follow(EntryId.CHUNK_BORDERS,
                    ((DebugRendererAccessor) minecraft.debugRenderer).mishmash$chunkBorders());
        }
    }
}
