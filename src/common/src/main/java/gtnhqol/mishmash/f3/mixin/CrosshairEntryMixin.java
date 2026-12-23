package gtnhqol.mishmash.f3.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import gtnhqol.mishmash.f3.F3;
import gtnhqol.mishmash.f3.legacy.EntryId;
import gtnhqol.mishmash.f3.legacy.LegacyF3;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The 3d_crosshair entry: switched off, F3 keeps the normal crosshair. */
@Mixin(Gui.class)
public abstract class CrosshairEntryMixin {

    //#if 1.20.1
    @ModifyExpressionValue(method = "renderCrosshair", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/Options;renderDebug:Z"))
    //#else
    @ModifyExpressionValue(method = "renderCrosshair", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/DebugScreenOverlay;showDebugScreen()Z"))
    //#endif
    private boolean mishmash$crosshair(boolean debug) {
        return debug && (!F3.panelsOn()
                || LegacyF3.entries().enabled(EntryId.THREE_DIMENSIONAL_CROSSHAIR.id, true));
    }
}
