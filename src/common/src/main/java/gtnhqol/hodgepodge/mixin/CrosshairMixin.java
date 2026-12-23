package gtnhqol.hodgepodge.mixin;

import gtnhqol.hodgepodge.Hodgepodge;
import gtnhqol.hodgepodge.client.ClientCompat;
//#if <=26.1.2
import net.minecraft.client.gui.Gui;
//#else
import net.minecraft.client.gui.Hud;
//#endif
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** No crosshair (nor the attack indicator drawn with it) under an open screen, except the chat. */
//#if <=26.1.2
@Mixin(Gui.class)
//#else
@Mixin(Hud.class)
//#endif
public abstract class CrosshairMixin {

    //#if <=1.21.1
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    //#else
    @Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
    //#endif
    private void hodgepodge$hideUnderScreens(CallbackInfo ci) {
        if (!Hodgepodge.settings.hideCrosshairInGui) return;
        Screen screen = ClientCompat.screen();
        if (screen != null && !(screen instanceof ChatScreen)) ci.cancel();
    }
}
