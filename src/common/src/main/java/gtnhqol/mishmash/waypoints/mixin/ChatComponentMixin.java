package gtnhqol.mishmash.waypoints.mixin;

import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.waypoints.client.ChatWaypoints;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Every new chat line passes here once; a redraw of the chat does not. */
@Mixin(ChatComponent.class)
public class ChatComponentMixin {

    //#if 1.20.1
    @ModifyVariable(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 0)
    //#elif 1.21.1
    @ModifyVariable(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 0)
    //#else
    @ModifyVariable(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageSource;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 0)
    //#endif
    private Component mishmash$linkCoordinates(Component message) {
        try {
            return ChatWaypoints.link(message);
        } catch (RuntimeException e) {
            // another mod's odd message must still reach the chat
            Mishmash.LOGGER.warn("Could not link the coordinates in a chat line", e);
            return message;
        }
    }
}
