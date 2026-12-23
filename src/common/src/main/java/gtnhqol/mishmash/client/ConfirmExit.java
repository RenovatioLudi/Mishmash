package gtnhqol.mishmash.client;

import gtnhqol.mishmash.Mishmash;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.OutOfMemoryScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;

/** Asks before the game closes, from the window's close button or "Quit Game", as GT New Horizons does. */
public final class ConfirmExit {

    /** Set once the player has said yes. */
    private static boolean confirmed;
    /** 26.x's timer for a close that hangs, held back while the window's close button is being asked about. */
    private static Runnable closeTimer;

    private ConfirmExit() {
    }

    /** Whether a request to close should be asked about rather than obeyed. */
    public static boolean wanted() {
        Minecraft minecraft = Minecraft.getInstance();
        if (confirmed || !Mishmash.settings.showConfirmExitWindow || !minecraft.isSameThread()) return false;
        // a loading screen covers the question, and closing is the only way out of a load that hangs
        if (ClientCompat.overlay() instanceof LoadingOverlay) return false;
        return !(ClientCompat.screen() instanceof OutOfMemoryScreen);
    }

    /** Called when the game is about to stop. True cancels that and shows the question. */
    public static boolean intercept() {
        // a window close that cannot be undone would ask again every frame, so let the game close instead
        if (!wanted() || !ClientCompat.clearCloseRequest()) return false;
        Screen current = ClientCompat.screen();
        if (!(current instanceof ConfirmExitScreen)) ClientCompat.setScreen(new ConfirmExitScreen(current));
        // another mod can refuse the screen; nothing would ever ask then, so let the game close
        return ClientCompat.screen() instanceof ConfirmExitScreen;
    }

    public static void holdCloseTimer(Runnable timer) {
        closeTimer = timer;
    }

    static void stay(Screen previous, String typedInChat) {
        closeTimer = null;
        // a sign has been sent off and closed by now: its editor would take text that goes nowhere
        ClientCompat.setScreen(previous instanceof AbstractSignEditScreen ? null : previous);
        EditBox input = chatInput(previous);
        if (input != null && typedInChat != null) input.setValue(typedInChat);
    }

    static EditBox chatInput(Screen screen) {
        if (!(screen instanceof ChatScreen)) return null;
        for (GuiEventListener child : screen.children()) {
            if (child instanceof EditBox box) return box;
        }
        return null;
    }

    static void quit(boolean stopAsking) {
        if (stopAsking) Mishmash.settings.setShowConfirmExitWindow(false);
        confirmed = true;
        if (closeTimer != null) closeTimer.run();
        Minecraft.getInstance().stop();
    }
}
