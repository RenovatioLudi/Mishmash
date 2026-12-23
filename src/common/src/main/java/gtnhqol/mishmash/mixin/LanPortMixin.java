package gtnhqol.mishmash.mixin;

import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.logic.LanPort;
import net.minecraft.util.HttpUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The port offered for Open to LAN. */
@Mixin(HttpUtil.class)
public abstract class LanPortMixin {

    @Inject(method = "getAvailablePort", at = @At("HEAD"), cancellable = true)
    private static void mishmash$fixedPort(CallbackInfoReturnable<Integer> cir) {
        int port = Mishmash.settings.defaultLanPort;
        if (Mishmash.settings.enableDefaultLanPort && port != 0 && LanPort.isFree(port)) cir.setReturnValue(port);
    }
}
