package gtnhqol.mishmash.mixin;

import gtnhqol.mishmash.client.ReplyCommand;
//#if <=26.3
import net.minecraft.client.multiplayer.ClientPacketListener;
//#else
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Each time the server sends its commands, "r" is added to them for the chat box. */
//#if <=26.3
@Mixin(ClientPacketListener.class)
//#else
@Mixin(ClientCommonPacketListenerImpl.class)
//#endif
public abstract class CommandListMixin {

    @Inject(method = "handleCommands", at = @At("TAIL"))
    private void mishmash$offerReply(CallbackInfo ci) {
        //#if <=26.3
        ReplyCommand.addNode(ReplyCommand.commandList((ClientPacketListener) (Object) this));
        //#else
        Object box = ((ClientCommonPacketListenerImpl) (Object) this).commandSuggestions();
        if (box instanceof CommandBoxAccessor accessor) ReplyCommand.addNode(accessor.mishmash$dispatcher());
        //#endif
    }
}
