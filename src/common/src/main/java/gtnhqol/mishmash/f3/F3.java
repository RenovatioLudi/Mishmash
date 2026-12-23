package gtnhqol.mishmash.f3;

import gtnhqol.mishmash.Mishmash;

/** The F3 screen as titled panels, for the versions that don't draw it that way themselves. */
public final class F3 {

    private static boolean available;

    private F3() {
    }

    /**
     * Call once from each loader's client start. F3-Backport draws the same panels, so ours stay out of its way when it
     * is installed ({@code backport}).
     */
    public static void init(boolean backport) {
        available = !backport;
    }

    // the setting is read as it is used, so a change on the config screen applies at once
    public static boolean panelsOn() {
        return available && Mishmash.settings.f3Screen;
    }

    /** After an error: the game draws its own screen for the rest of the session. */
    public static void disable(Exception cause) {
        available = false;
        Mishmash.LOGGER.error("The F3 panels failed; the game's own F3 screen is used until it restarts", cause);
    }
}
