package gtnhqol.mishmash.mixin;

import gtnhqol.mishmash.client.ReplyCommand;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ReplyCommandMixin {

    @Inject(method = "sendCommand", at = @At("HEAD"), cancellable = true)
    private void mishmash$reply(String command, CallbackInfo ci) {
        if (ReplyCommand.run((ClientPacketListener) (Object) this, command)) ci.cancel();
    }
}
