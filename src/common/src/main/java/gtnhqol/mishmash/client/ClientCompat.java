package gtnhqol.mishmash.client;

import gtnhqol.mishmash.mixin.OverlayAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
//#if <=1.21.1
import org.lwjgl.glfw.GLFW;
//#endif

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

    public static void setScreen(Screen screen) {
        //#if <=26.1.2
        Minecraft.getInstance().setScreen(screen);
        //#else
        Minecraft.getInstance().gui.setScreen(screen);
        //#endif
    }

    public static Overlay overlay() {
        //#if <=26.1.2
        return Minecraft.getInstance().getOverlay();
        //#else
        return Minecraft.getInstance().gui.overlay();
        //#endif
    }

    /** Undoes the window's close button, which the game would otherwise act on again every frame. */
    public static void clearCloseRequest() {
        //#if <=1.21.1
        GLFW.glfwSetWindowShouldClose(Minecraft.getInstance().getWindow().getWindow(), false);
        //#else
        ((CloseRequest) (Object) Minecraft.getInstance().getWindow()).mishmash$clearCloseRequest();
        //#endif
    }

    /** Shows a message above the hotbar for {@code ticks} ticks. */
    public static void overlayMessage(Component message, int ticks) {
        Minecraft minecraft = Minecraft.getInstance();
        //#if <=26.1.2
        minecraft.gui.setOverlayMessage(message, false);
        ((OverlayAccessor) minecraft.gui).mishmash$setOverlayMessageTime(ticks);
        //#else
        minecraft.gui.hud.setOverlayMessage(message, false);
        ((OverlayAccessor) minecraft.gui.hud).mishmash$setOverlayMessageTime(ticks);
        //#endif
    }
}
