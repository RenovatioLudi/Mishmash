package gtnhqol.mishmash.tabfaces;

import java.util.List;

/** Tells a server entry's player list tooltip from other tooltips, by its text, as TabFaces does. */
public final class Lines {

    private Lines() {
    }

    /**
     * The first server whose player list reads as the tooltip does, or -1. Both sides are the text as the game draws
     * it, so formatting codes are gone from both.
     */
    public static int match(List<String> tooltip, List<List<String>> playerLists) {
        return tooltip.isEmpty() ? -1 : playerLists.indexOf(tooltip);
    }

    /** Which player of the ping's sample a line names, or -1. Formatted names are servers' fake info lines. */
    public static int sampleIndex(String line, List<String> sampleNames) {
        if (line.indexOf('\u00a7') >= 0) return -1;
        return sampleNames.indexOf(line);
    }
}
