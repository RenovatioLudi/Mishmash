package gtnhqol.mishmash.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.logic.MusicDelay;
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
    private int mishmash$afterTrack(int vanilla) {
        return mishmash$applies() ? mishmash$delay() : vanilla;
    }
    //#if <=26.1.2

    // leaving a dimension, among other things, stops the track and would leave the track type's longest wait
    @Inject(method = "stopPlaying()V", require = 0, at = @At("HEAD"))
    private void mishmash$afterStop(CallbackInfo ci) {
        if (currentMusic != null && mishmash$applies()) nextSongDelay = mishmash$delay();
    }
    //#endif
    //#if >=26.2

    // leaving a dimension, among other things, restarts the wait
    @ModifyExpressionValue(method = "stopPlaying()V", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/sounds/MusicManager$MusicFrequency;getNextSongDelay(Lnet/minecraft/sounds/Music;Lnet/minecraft/util/RandomSource;)I"))
    private int mishmash$afterStop(int vanilla) {
        return mishmash$applies() ? mishmash$delay() : vanilla;
    }
    //#endif
    //#if >=26.1.2

    // and so does choosing a Music Frequency
    @ModifyExpressionValue(method = "setMinutesBetweenSongs", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/sounds/MusicManager$MusicFrequency;getNextSongDelay(Lnet/minecraft/sounds/Music;Lnet/minecraft/util/RandomSource;)I"))
    private int mishmash$afterChoosing(int vanilla) {
        return mishmash$applies() ? mishmash$delay() : vanilla;
    }
    //#endif

    // the game cuts any wait down to the track type's own maximum, which would undo a longer setting
    //#if <=1.21.1
    @ModifyExpressionValue(method = "tick", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/sounds/Music;getMaxDelay()I"))
    private int mishmash$upperLimit(int vanilla) {
        return mishmash$applies() ? Math.max(vanilla, mishmash$longest()) : vanilla;
    }
    //#elif >=26.2
    @ModifyExpressionValue(method = "tick", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/sounds/Music;maxDelay()I"))
    private int mishmash$upperLimit(int vanilla) {
        return mishmash$applies() ? Math.max(vanilla, mishmash$longest()) : vanilla;
    }
    //#endif
    //#if 26.1.2

    // 26.1 also rolls a new upper limit every tick, which would pull a longer setting back down
    @ModifyExpressionValue(method = "tick", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/sounds/MusicManager$MusicFrequency;getNextSongDelay(Lnet/minecraft/sounds/Music;Lnet/minecraft/util/RandomSource;)I",
            ordinal = 1))
    private int mishmash$upperLimit(int vanilla) {
        Music music = minecraft.getSituationalMusic();
        return mishmash$applies() && music != null ? Math.max(music.maxDelay(), mishmash$longest()) : vanilla;
    }
    //#endif

    private boolean mishmash$applies() {
        if (!Mishmash.settings.configurableMusicDelay) return false;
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

    private int mishmash$delay() {
        return Mth.nextInt(random, MusicDelay.shortest(Mishmash.settings.musicDelayMinSeconds), mishmash$longest());
    }

    private int mishmash$longest() {
        return MusicDelay.longest(Mishmash.settings.musicDelayMinSeconds, Mishmash.settings.musicDelayMaxSeconds);
    }
}
