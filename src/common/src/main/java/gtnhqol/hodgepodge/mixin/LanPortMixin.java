package gtnhqol.hodgepodge.mixin;

import gtnhqol.hodgepodge.Hodgepodge;
import gtnhqol.hodgepodge.logic.LanPort;
import net.minecraft.util.HttpUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The port offered for Open to LAN. */
@Mixin(HttpUtil.class)
public abstract class LanPortMixin {

    @Inject(method = "getAvailablePort", at = @At("HEAD"), cancellable = true)
    private static void hodgepodge$fixedPort(CallbackInfoReturnable<Integer> cir) {
        int port = Hodgepodge.settings.defaultLanPort;
        if (Hodgepodge.settings.enableDefaultLanPort && port != 0 && LanPort.isFree(port)) cir.setReturnValue(port);
    }
}
