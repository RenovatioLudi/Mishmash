package gtnhqol.hodgepodge.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import gtnhqol.hodgepodge.Hodgepodge;
import gtnhqol.hodgepodge.logic.MusicDelay;
import net.minecraft.client.Minecraft;
//#if <=26.1.2
import net.minecraft.client.resources.sounds.SoundInstance;
//#endif
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.sounds.Music;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
//#if <=26.1.2
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//#endif

/** The wait between two music tracks. */
@Mixin(MusicManager.class)
public abstract class MusicMixin {

    @Shadow
    @Final
    private Minecraft minecraft;
    @Shadow
    @Final
    private RandomSource random;
    //#if <=26.1.2
    @Shadow
    private SoundInstance currentMusic;
    @Shadow
    private int nextSongDelay;
    //#endif
    //#if >=26.1.2
    @Shadow
    private MusicManager.MusicFrequency gameMusicFrequency;
    //#endif

    //#if <=1.21.1
    // the second nextInt in tick() is the wait after a track ends; the first is the one when the kind of music changes
    @ModifyExpressionValue(method = "tick", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/util/Mth;nextInt(Lnet/minecraft/util/RandomSource;II)I", ordinal = 1))
    //#else
    @ModifyExpressionValue(method = "tick", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/sounds/MusicManager$MusicFrequency;getNextSongDelay(Lnet/minecraft/sounds/Music;Lnet/minecraft/util/RandomSource;)I",
            ordinal = 0))
    //#endif
    private int hodgepodge$afterTrack(int vanilla) {
        return hodgepodge$applies() ? hodgepodge$delay() : vanilla;
    }
    //#if <=26.1.2

    // leaving a dimension, among other things, stops the track and would leave the track type's longest wait
    @Inject(method = "stopPlaying()V", require = 0, at = @At("HEAD"))
    private void hodgepodge$afterStop(CallbackInfo ci) {
        if (currentMusic != null && hodgepodge$applies()) nextSongDelay = hodgepodge$delay();
    }
    //#endif
    //#if >=26.2

    // leaving a dimension, among other things, restarts the wait
    @ModifyExpressionValue(method = "stopPlaying()V", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/sounds/MusicManager$MusicFrequency;getNextSongDelay(Lnet/minecraft/sounds/Music;Lnet/minecraft/util/RandomSource;)I"))
    private int hodgepodge$afterStop(int vanilla) {
        return hodgepodge$applies() ? hodgepodge$delay() : vanilla;
    }
    //#endif
    //#if >=26.1.2

    // and so does choosing a Music Frequency
    @ModifyExpressionValue(method = "setMinutesBetweenSongs", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/sounds/MusicManager$MusicFrequency;getNextSongDelay(Lnet/minecraft/sounds/Music;Lnet/minecraft/util/RandomSource;)I"))
    private int hodgepodge$afterChoosing(int vanilla) {
        return hodgepodge$applies() ? hodgepodge$delay() : vanilla;
    }
    //#endif

    // the game cuts any wait down to the track type's own maximum, which would undo a longer setting
    //#if <=1.21.1
    @ModifyExpressionValue(method = "tick", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/sounds/Music;getMaxDelay()I"))
    private int hodgepodge$upperLimit(int vanilla) {
        return hodgepodge$applies() ? Math.max(vanilla, hodgepodge$longest()) : vanilla;
    }
    //#elif >=26.2
    @ModifyExpressionValue(method = "tick", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/sounds/Music;maxDelay()I"))
    private int hodgepodge$upperLimit(int vanilla) {
        return hodgepodge$applies() ? Math.max(vanilla, hodgepodge$longest()) : vanilla;
    }
    //#endif
    //#if 26.1.2

    // 26.1 also rolls a new upper limit every tick, which would pull a longer setting back down
    @ModifyExpressionValue(method = "tick", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/sounds/MusicManager$MusicFrequency;getNextSongDelay(Lnet/minecraft/sounds/Music;Lnet/minecraft/util/RandomSource;)I",
            ordinal = 1))
    private int hodgepodge$upperLimit(int vanilla) {
        Music music = minecraft.getSituationalMusic();
        return hodgepodge$applies() && music != null ? Math.max(music.maxDelay(), hodgepodge$longest()) : vanilla;
    }
    //#endif

    private boolean hodgepodge$applies() {
        if (!Hodgepodge.settings.configurableMusicDelay) return false;
        //#if >=26.1.2
        if (gameMusicFrequency != MusicManager.MusicFrequency.DEFAULT) return false;
        //#endif
        Music music = minecraft.getSituationalMusic();
        if (music == null) return true;
        //#if <=1.21.1
        String event = String.valueOf(music.getEvent().value().getLocation());
        //#else
        String event = String.valueOf(music.sound().value().location());
        //#endif
        return !MusicDelay.keepsVanillaTiming(event);
    }

    private int hodgepodge$delay() {
        return Mth.nextInt(random, MusicDelay.shortest(Hodgepodge.settings.musicDelayMinSeconds), hodgepodge$longest());
    }

    private int hodgepodge$longest() {
        return MusicDelay.longest(Hodgepodge.settings.musicDelayMinSeconds, Hodgepodge.settings.musicDelayMaxSeconds);
    }
}
