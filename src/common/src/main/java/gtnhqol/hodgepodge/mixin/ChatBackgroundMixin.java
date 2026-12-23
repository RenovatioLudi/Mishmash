package gtnhqol.hodgepodge.mixin;

import gtnhqol.hodgepodge.Hodgepodge;
//#if <=1.21.1
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import gtnhqol.hodgepodge.client.ClientCompat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//#else
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//#endif

/** No dark box behind chat lines while the chat is closed. Text and the message indicator bar stay. */
//#if <=1.21.1
@Mixin(ChatComponent.class)
public abstract class ChatBackgroundMixin {

    // the first fill() in render is the box behind a line, the third the box behind the waiting message count
    @WrapWithCondition(method = "render", require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V", ordinal = 0))
    private boolean hodgepodge$lineBox(GuiGraphics graphics, int x1, int y1, int x2, int y2, int color) {
        return !hodgepodge$hidden();
    }

    @WrapWithCondition(method = "render", require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V", ordinal = 2))
    private boolean hodgepodge$queueBox(GuiGraphics graphics, int x1, int y1, int x2, int y2, int color) {
        return !hodgepodge$hidden();
    }

    private static boolean hodgepodge$hidden() {
        return Hodgepodge.settings.transparentChat && !(ClientCompat.screen() instanceof ChatScreen);
    }
}
//#else
// used only to draw the closed chat; the indicator bar is not drawn through fill()
@Mixin(targets = "net.minecraft.client.gui.components.ChatComponent$DrawingBackgroundGraphicsAccess")
public abstract class ChatBackgroundMixin {

    @Inject(method = "fill(IIIII)V", at = @At("HEAD"), cancellable = true)
    private void hodgepodge$noBox(int x0, int y0, int x1, int y1, int color, CallbackInfo ci) {
        if (Hodgepodge.settings.transparentChat) ci.cancel();
    }
}
//#endif
