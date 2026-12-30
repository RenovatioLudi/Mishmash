package gtnhqol.mishmash.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.client.gui.screens.Screen;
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

    /**
     * Undoes the window's close button, which the game would otherwise act on again every frame. False when it
     * cannot be undone, because the window mixin did not load.
     */
    public static boolean clearCloseRequest() {
        //#if <=1.21.1
        GLFW.glfwSetWindowShouldClose(Minecraft.getInstance().getWindow().getWindow(), false);
        return true;
        //#else
        Object window = Minecraft.getInstance().getWindow();
        if (!(window instanceof CloseRequest request)) return false;
        request.mishmash$clearCloseRequest();
        return true;
        //#endif
    }
}
