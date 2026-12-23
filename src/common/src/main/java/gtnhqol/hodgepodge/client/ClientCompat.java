package gtnhqol.hodgepodge.client;

import gtnhqol.hodgepodge.mixin.OverlayAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** The few calls that moved between versions. */
public final class ClientCompat {

    private ClientCompat() {
    }

    public static Screen screen() {
        //#if <=26.1.2
        return Minecraft.getInstance().screen;
        //#else
        return Minecraft.getInstance().gui.screen();
        //#endif
    }

    /** Shows a message above the hotbar for {@code ticks} ticks. */
    public static void overlayMessage(Component message, int ticks) {
        Minecraft minecraft = Minecraft.getInstance();
        //#if <=26.1.2
        minecraft.gui.setOverlayMessage(message, false);
        ((OverlayAccessor) minecraft.gui).hodgepodge$setOverlayMessageTime(ticks);
        //#else
        minecraft.gui.hud.setOverlayMessage(message, false);
        ((OverlayAccessor) minecraft.gui.hud).hodgepodge$setOverlayMessageTime(ticks);
        //#endif
    }
}
