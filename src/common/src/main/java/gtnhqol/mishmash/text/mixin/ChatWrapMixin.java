package gtnhqol.mishmash.text.mixin;

import gtnhqol.mishmash.text.StyledText;
import net.minecraft.client.gui.components.ComponentRenderUtils;
import net.minecraft.network.chat.FormattedText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Only chat is cut into lines here. The message has had its colour codes stripped by now if chat colours are off. */
@Mixin(ComponentRenderUtils.class)
public class ChatWrapMixin {

    @ModifyArg(method = "wrapComponents", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/StringSplitter;"
            + "splitLines(Lnet/minecraft/network/chat/FormattedText;ILnet/minecraft/network/chat/Style;"
            + "Ljava/util/function/BiConsumer;)V"), index = 0)
    private static FormattedText mishmash$spreadGradients(FormattedText message) {
        return StyledText.spreadChatGradients(message);
    }
}
