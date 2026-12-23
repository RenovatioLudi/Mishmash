package gtnhqol.hodgepodge.mixin;

import gtnhqol.hodgepodge.client.ChatHistory;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Deleting a world also deletes its command history. */
@Mixin(LevelStorageSource.LevelStorageAccess.class)
public abstract class LevelDeleteMixin {

    @Shadow
    public abstract String getLevelId();

    @Inject(method = "deleteLevel", at = @At("TAIL"))
    private void hodgepodge$deleteHistory(CallbackInfo ci) {
        ChatHistory.deleteWorld(getLevelId());
    }
}
