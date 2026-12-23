package gtnhqol.hodgepodge.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import gtnhqol.hodgepodge.Hodgepodge;
import net.minecraft.client.renderer.GameRenderer;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Whether the held item is drawn while the HUD is hidden. */
@Mixin(GameRenderer.class)
public abstract class HandMixin {

    //#if <=1.21.1
    @ModifyExpressionValue(method = "renderItemInHand", require = 0, at = @At(value = "FIELD",
            opcode = Opcodes.GETFIELD, target = "Lnet/minecraft/client/Options;hideGui:Z"))
    //#elif <=26.1.2
    @ModifyExpressionValue(method = "renderItemInHand", require = 0, at = @At(value = "FIELD",
            opcode = Opcodes.GETFIELD, target = "Lnet/minecraft/client/renderer/state/OptionsRenderState;hideGui:Z"))
    //#else
    @ModifyExpressionValue(method = "renderItemInHand", require = 0, at = @At(value = "FIELD",
            opcode = Opcodes.GETFIELD, target = "Lnet/minecraft/client/renderer/state/gui/GuiRenderState;isHudHidden:Z"))
    //#endif
    private boolean hodgepodge$hidesHand(boolean hudHidden) {
        return Hodgepodge.F1.hidesHand(hudHidden, Hodgepodge.settings.f1ShowHand);
    }
}
