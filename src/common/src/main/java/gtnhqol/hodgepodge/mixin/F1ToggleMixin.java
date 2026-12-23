package gtnhqol.hodgepodge.mixin;

import gtnhqol.hodgepodge.Hodgepodge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//#if <=1.21.1
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Options;
import org.objectweb.asm.Opcodes;
//#elif 26.1.2
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import org.objectweb.asm.Opcodes;
//#else
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//#endif

/** What pressing F1 does to the HUD. */
//#if <=1.21.1
@Mixin(KeyboardHandler.class)
public abstract class F1ToggleMixin {

    @WrapOperation(method = "keyPress", require = 0,
            at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD, target = "Lnet/minecraft/client/Options;hideGui:Z"))
    private void hodgepodge$cycle(Options options, boolean vanilla, Operation<Void> original) {
        original.call(options, Hodgepodge.F1.toggle(options.hideGui, Hodgepodge.settings.f1ShowHand));
    }
}
//#elif 26.1.2
@Mixin(Minecraft.class)
public abstract class F1ToggleMixin {

    @WrapOperation(method = "handleKeybinds", require = 0,
            at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD, target = "Lnet/minecraft/client/Options;hideGui:Z"))
    private void hodgepodge$cycle(Options options, boolean vanilla, Operation<Void> original) {
        original.call(options, Hodgepodge.F1.toggle(options.hideGui, Hodgepodge.settings.f1ShowHand));
    }
}
//#else
@Mixin(Hud.class)
public abstract class F1ToggleMixin {

    @Shadow
    private boolean isHidden;

    @Inject(method = "toggle", at = @At("HEAD"), cancellable = true)
    private void hodgepodge$cycle(CallbackInfo ci) {
        if (!Hodgepodge.settings.f1ShowHand) return;
        isHidden = Hodgepodge.F1.toggle(isHidden, true);
        ci.cancel();
    }
}
//#endif
