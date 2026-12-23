package gtnhqol.hodgepodge.mixin;

import gtnhqol.hodgepodge.Hodgepodge;
import gtnhqol.hodgepodge.logic.VolumeCurve;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//#if <=1.21.1
import com.mojang.blaze3d.audio.Listener;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
//#else
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.sounds.SoundEngine;
//#endif

/** The Master Volume slider on a squared curve. */
//#if <=1.21.1
@Mixin(Listener.class)
//#else
@Mixin(SoundEngine.class)
//#endif
public abstract class VolumeCurveMixin {

    //#if <=1.21.1
    // here the master volume is the listener's gain. Hooked at the setter, which other mods call too.
    @ModifyVariable(method = "setGain", require = 0, at = @At("HEAD"), argsOnly = true)
    private float hodgepodge$curvedVolume(float gain) {
        return hodgepodge$curve(gain);
    }
    //#else
    // here every sound's own volume is multiplied by the master volume
    @ModifyExpressionValue(method = "calculateVolume(FLnet/minecraft/sounds/SoundSource;)F", require = 0,
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/Options;getFinalSoundSourceVolume(Lnet/minecraft/sounds/SoundSource;)F"))
    private float hodgepodge$curvedVolume(float volume) {
        return hodgepodge$curve(volume);
    }
    //#endif

    private static float hodgepodge$curve(float volume) {
        if (!Hodgepodge.settings.logarithmicVolumeControl) return volume;
        // the slider itself, not getSoundSourceVolume, which other mods scale
        float master = Minecraft.getInstance().options.getSoundSourceOptionInstance(SoundSource.MASTER).get().floatValue();
        return VolumeCurve.apply(volume, master);
    }
}
