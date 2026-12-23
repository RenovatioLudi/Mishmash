package gtnhqol.hodgepodge.mixin;

import gtnhqol.hodgepodge.Hodgepodge;
import gtnhqol.hodgepodge.logic.VolumeCurve;
//#if >=26.1.2
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Options;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
//#endif
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//#if <=1.21.1
import org.spongepowered.asm.mixin.injection.ModifyArg;
//#endif

/** The Master Volume slider on a squared curve. */
@Mixin(SoundEngine.class)
public abstract class VolumeCurveMixin {

    //#if <=1.21.1
    // here the master volume is the listener's gain, set when sound starts and when the slider moves
    @ModifyArg(method = {"loadLibrary", "updateCategoryVolume"}, require = 0, at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/audio/Listener;setGain(F)V"))
    private float hodgepodge$curvedVolume(float master) {
        return Hodgepodge.settings.logarithmicVolumeControl ? VolumeCurve.master(master) : master;
    }
    //#else
    @Shadow
    @Final
    private Options options;

    // here every sound's own volume is multiplied by the master volume
    @ModifyExpressionValue(method = "calculateVolume(FLnet/minecraft/sounds/SoundSource;)F", require = 0,
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/Options;getFinalSoundSourceVolume(Lnet/minecraft/sounds/SoundSource;)F"))
    private float hodgepodge$curvedVolume(float volume) {
        return Hodgepodge.settings.logarithmicVolumeControl
                ? VolumeCurve.withMaster(volume, options.getSoundSourceVolume(SoundSource.MASTER))
                : volume;
    }
    //#endif
}
