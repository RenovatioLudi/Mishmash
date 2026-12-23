package gtnhqol.mishmash.mixin;

import com.mojang.authlib.GameProfile;
import gtnhqol.mishmash.client.ReplyCommand;
import java.time.Instant;
import net.minecraft.client.multiplayer.chat.ChatListener;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Notes who whispered last. */
@Mixin(ChatListener.class)
public abstract class WhisperMixin {

    /** Only messages that reach the screen count, so a blocked player is never replied to. */
    @Inject(method = "showMessageToPlayer", at = @At("RETURN"))
    private void mishmash$whisper(ChatType.Bound bound, PlayerChatMessage message, Component shown, GameProfile sender,
            boolean onlySecure, Instant received, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) ReplyCommand.heard(bound, sender);
    }

    @Inject(method = "handleDisguisedChatMessage", at = @At("HEAD"))
    private void mishmash$disguisedWhisper(Component message, ChatType.Bound bound, CallbackInfo ci) {
        ReplyCommand.heardDisguised(bound);
    }

    @Inject(method = "handleSystemMessage", at = @At("HEAD"))
    private void mishmash$systemWhisper(Component message, boolean remote, CallbackInfo ci) {
        ReplyCommand.heardSystem(message);
    }
}
