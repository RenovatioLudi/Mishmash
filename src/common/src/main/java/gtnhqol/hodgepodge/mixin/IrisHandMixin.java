package gtnhqol.hodgepodge.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import gtnhqol.hodgepodge.Hodgepodge;
//#if <=26.1.2
import org.objectweb.asm.Opcodes;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * {@link HandMixin} for Iris and Oculus, which draw the hand themselves while shaders are on. Does nothing without them.
 */
@Pseudo
@Mixin(targets = {"net.irisshaders.iris.pathways.HandRenderer", "net.coderbot.iris.pipeline.HandRenderer"}, remap = false)
public abstract class IrisHandMixin {

    //#if <=26.1.2
    @ModifyExpressionValue(method = "canRender", require = 0, at = @At(value = "FIELD", opcode = Opcodes.GETFIELD,
            target = "Lnet/minecraft/client/Options;hideGui:Z", remap = true))
    //#else
    @ModifyExpressionValue(method = "canRender", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Hud;isHidden()Z", remap = true))
    //#endif
    private boolean hodgepodge$hidesHand(boolean hudHidden) {
        return Hodgepodge.F1.hidesHand(hudHidden, Hodgepodge.settings.f1ShowHand);
    }
}
