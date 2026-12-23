package gtnhqol.mishmash.f3;

import gtnhqol.mishmash.Mishmash;

/** The F3 screen as titled panels, for the versions that don't draw it that way themselves. */
public final class F3 {

    private static boolean panels;

    private F3() {
    }

    /**
     * Call once from each loader's client start, after the settings are read. F3-Backport draws the same panels, so
     * ours stay out of its way when it is installed ({@code backport}).
     */
    public static void init(boolean backport) {
        panels = Mishmash.settings.f3Screen && !backport;
    }

    public static boolean panelsOn() {
        return panels;
    }

    /** After an error: the game draws its own screen for the rest of the session. */
    public static void disable(Exception cause) {
        panels = false;
        Mishmash.LOGGER.error("The F3 panels failed; the game's own F3 screen is used until it restarts", cause);
    }
}
