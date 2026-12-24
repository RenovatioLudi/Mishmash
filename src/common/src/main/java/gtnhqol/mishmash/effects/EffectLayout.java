package gtnhqol.mishmash.effects;

import java.util.List;

/**
 * Where the status effect list puts things, in GUI pixels. The positions, sizes and blink timing are those of
 * bspkrs' Status Effect HUD for 1.7.10.
 */
public final class EffectLayout {

    public static final List<String> POSITIONS = List.of("topleft", "topcenter", "topright", "middleleft",
            "middlecenter", "middleright", "bottomleft", "bottomcenter", "bottomright");

    /** The inventory's effect box as far as it can be seen. */
    public static final int BOX_WIDTH = 120;
    public static final int BOX_HEIGHT = 32;

    private EffectLayout() {
    }

    /** One row. With {@code textEndsAtX} the name and the time end at {@code textX}, else they start there. */
    public record Row(int boxX, int boxY, int iconX, int iconY, int textX, boolean textEndsAtX, int nameY, int timeY) {
    }

    public static int rowHeight(boolean background, boolean names, int rows) {
        if (background && rows > 5) return 132 / (rows - 1);
        if (background) return 33;
        return names ? 20 : 18;
    }

    public static int top(String position, int screenHeight, int rows, int rowHeight, int yOffset,
            boolean offsetWhenInTheMiddle, int bottomCenterOffset) {
        if (position.startsWith("middle")) {
            return screenHeight / 2 - rows * rowHeight / 2 + (offsetWhenInTheMiddle ? yOffset : 0);
        }
        if (position.equals("bottomcenter")) return screenHeight - rows * rowHeight - bottomCenterOffset;
        if (position.startsWith("bottom")) return screenHeight - rows * rowHeight - yOffset;
        return yOffset;
    }

    /**
     * @param textWidth the width of the row's name, or of "0:00" when names are off
     * @param y         the row's top
     */
    public static Row row(String position, int screenWidth, int textWidth, int y, boolean background, boolean names,
            int xOffset, boolean offsetWhenCentered) {
        int timeBelowName = names ? 10 : 5;
        int textY = y + (background ? 6 : 0);
        if (position.endsWith("right")) {
            int edge = screenWidth - xOffset;
            return new Row(edge - BOX_WIDTH, y, edge - (background ? 24 : 18), y + (background ? 7 : 0),
                    edge - (background ? 28 : 22), true, textY, textY + timeBelowName);
        }
        int width = background ? BOX_WIDTH : 22 + textWidth;
        int x = position.endsWith("center")
                ? screenWidth / 2 - width / 2 + (offsetWhenCentered ? xOffset : 0)
                : xOffset;
        return new Row(x, y, x + (background ? 6 : 0), y + (background ? 7 : 0), x + (background ? 28 : 22), false,
                textY, textY + timeBelowName);
    }

    /**
     * Whether a blinking time or icon is drawn now. Effects that have lasted 20 seconds or less never blink, nor do
     * infinite ones (a negative duration).
     */
    public static boolean blinkVisible(int ticksLeft, int longestSeen, int blinkSeconds) {
        if (ticksLeft < 0 || longestSeen <= 400 || ticksLeft / 20 > blinkSeconds) return true;
        return ticksLeft % 20 < 10;
    }

    /**
     * The time left as GTNH writes it: minutes and seconds without a leading zero, as 1.7.10 did, and hours in front
     * past an hour, as Hodgepodge has it.
     */
    public static String time(int ticksLeft, float ticksPerSecond) {
        int seconds = (int) (ticksLeft / ticksPerSecond);
        int minutes = seconds / 60;
        String rest = (seconds % 60 < 10 ? ":0" : ":") + seconds % 60;
        if (minutes < 60) return minutes + rest;
        return minutes / 60 + (minutes % 60 < 10 ? ":0" : ":") + minutes % 60 + rest;
    }

    /** What follows the name: II to X, then the plain number. Level I has nothing. */
    public static String level(int amplifier) {
        String[] roman = {"II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        if (amplifier < 1) return "";
        return " " + (amplifier <= roman.length ? roman[amplifier - 1] : String.valueOf(amplifier + 1));
    }

    /** 1.7.10 kept effects in a map that runs by potion id modulo 16, so this is the order its list had. */
    public static int legacyOrder(int legacyId) {
        return (legacyId & 15) << 16 | legacyId;
    }
}
