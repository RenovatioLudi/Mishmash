package gtnhqol.hodgepodge.mixin;

import gtnhqol.hodgepodge.Hodgepodge;
import gtnhqol.hodgepodge.client.ChatHistory;
import net.minecraft.client.gui.components.ChatComponent;
//#if 1.20.1
import java.util.List;
//#else
import net.minecraft.util.ArrayListDeque;
//#endif
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Longer chat, and the sent message history of the current world or server. */
@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin {

    @Shadow
    @Final
    //#if 1.20.1
    private List<String> recentChat;
    //#else
    private ArrayListDeque<String> recentChat;
    //#endif

    // require = 0: chat mods change these numbers too, and theirs should win rather than stop the game
    //#if 1.20.1
    @ModifyConstant(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;ILnet/minecraft/client/GuiMessageTag;Z)V",
            constant = @Constant(intValue = 100), require = 0)
    //#else
    @ModifyConstant(method = {"addMessageToDisplayQueue", "addMessageToQueue"},
            constant = @Constant(intValue = 100), require = 0)
    //#endif
    private int hodgepodge$chatLength(int vanilla) {
        return Hodgepodge.settings.longerChat ? Math.max(vanilla, Hodgepodge.settings.chatLength) : vanilla;
    }

    //#if >=1.21.1
    @ModifyConstant(method = "addRecentChat", constant = @Constant(intValue = 100), require = 0)
    private int hodgepodge$historyLength(int vanilla) {
        return Hodgepodge.settings.persistCommandHistory
                ? Math.max(vanilla, Hodgepodge.settings.commandHistoryLength)
                : vanilla;
    }
    //#endif

    @Inject(method = "getRecentChat", at = @At("HEAD"))
    private void hodgepodge$loadHistory(CallbackInfoReturnable<Object> cir) {
        ChatHistory.sync(recentChat);
    }

    @Inject(method = "addRecentChat", at = @At("HEAD"))
    private void hodgepodge$loadBeforeAdding(String message, CallbackInfo ci) {
        ChatHistory.sync(recentChat);
    }

    @Inject(method = "addRecentChat", at = @At("TAIL"))
    private void hodgepodge$saveHistory(String message, CallbackInfo ci) {
        ChatHistory.save(recentChat);
    }

    @Inject(method = "clearMessages", at = @At("TAIL"))
    private void hodgepodge$forgetHistory(boolean history, CallbackInfo ci) {
        if (history) ChatHistory.forget();
    }
}
