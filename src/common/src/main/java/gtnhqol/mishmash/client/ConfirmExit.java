package gtnhqol.mishmash.client;

import gtnhqol.mishmash.Mishmash;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.OutOfMemoryScreen;
import net.minecraft.client.gui.screens.Screen;

/** Asks before the game closes, from the window's close button or "Quit Game", as GT New Horizons does. */
public final class ConfirmExit {

    /** Set once the player has said yes. */
    private static boolean confirmed;

    private ConfirmExit() {
    }

    /** Whether a request to close should be asked about rather than obeyed. */
    public static boolean wanted() {
        Minecraft minecraft = Minecraft.getInstance();
        if (confirmed || !Mishmash.settings.showConfirmExitWindow || !minecraft.isSameThread()) return false;
        // still loading for the first time: closing is the only way out of a load that hangs
        if (ClientCompat.overlay() instanceof LoadingOverlay && minecraft.level == null) return false;
        return !(ClientCompat.screen() instanceof OutOfMemoryScreen);
    }

    /** Called when the game is about to stop. True cancels that and shows the question. */
    public static boolean intercept() {
        // a window close that cannot be undone would ask again every frame, so let the game close instead
        if (!wanted() || !ClientCompat.clearCloseRequest()) return false;
        Screen current = ClientCompat.screen();
        if (!(current instanceof ConfirmExitScreen)) ClientCompat.setScreen(new ConfirmExitScreen(current));
        return true;
    }

    static void quit(boolean stopAsking) {
        if (stopAsking) Mishmash.settings.setShowConfirmExitWindow(false);
        confirmed = true;
        Minecraft.getInstance().stop();
    }
}
