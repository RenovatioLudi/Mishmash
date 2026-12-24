package gtnhqol.mishmash.waypoints;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Finds coordinates in a line of chat, and writes the command each map mod runs from its own chat links. */
public final class ChatCoordinates {

    private static final int FARTHEST = 30_000_000;
    private static final String NUMBER = "(-?\\d{1,8}(?:\\.\\d+)?)";
    private static final Pattern LABELLED = Pattern.compile("(?i)(?<![\\w])x\\s*[:=]?\\s*" + NUMBER
            + "\\s*[,;/]?\\s*(?:y\\s*[:=]?\\s*" + NUMBER + "\\s*[,;/]?\\s*)?z\\s*[:=]?\\s*" + NUMBER + "(?![\\w])");
    private static final Pattern PLAIN = Pattern.compile("(?<![\\w.:\\-/#\u00a7])" + NUMBER + "(?:\\s*,\\s*|\\s+)"
            + NUMBER + "(?:\\s*,\\s*|\\s+)" + NUMBER + "(?![\\w:/%]|[.,]?\\d)");
    /** More numbers on either side make it a list of something else. */
    private static final Pattern NUMBER_BEFORE = Pattern.compile("\\d[\\s,]+$");
    private static final Pattern NUMBER_AFTER = Pattern.compile("^[\\s,]+-?\\d");

    private ChatCoordinates() {
    }

    /** Coordinates at {@code start} to {@code end} of the line. {@code y} is null when the line gives none. */
    public record Found(int start, int end, int x, Integer y, int z, boolean labelled) {
    }

    public static List<Found> find(String line) {
        List<Found> found = new ArrayList<>();
        Matcher labelled = LABELLED.matcher(line);
        while (labelled.find()) {
            add(found, labelled.start(), labelled.end(), labelled.group(1), labelled.group(2), labelled.group(3), true);
        }
        Matcher plain = PLAIN.matcher(line);
        while (plain.find()) {
            if (NUMBER_BEFORE.matcher(line.substring(0, plain.start())).find()
                    || NUMBER_AFTER.matcher(line.substring(plain.end())).find()) continue;
            add(found, plain.start(), plain.end(), plain.group(1), plain.group(2), plain.group(3), false);
        }
        found.sort(Comparator.comparingInt(Found::start));
        return found;
    }

    private static void add(List<Found> found, int start, int end, String x, String y, String z, boolean labelled) {
        for (Found other : found) {
            if (start < other.end() && other.start() < end) return;
        }
        double east = Double.parseDouble(x);
        double south = Double.parseDouble(z);
        if (Math.abs(east) > FARTHEST || Math.abs(south) > FARTHEST) return;
        Integer height = null;
        if (y != null) {
            double up = Math.floor(Double.parseDouble(y));
            if (up < -2048 || up > 2047) return;
            height = (int) up;
        }
        // "1, 2, 3" is counting, not a place
        if (!labelled && Math.abs(east) < 10 && Math.abs(south) < 10) return;
        found.add(new Found(start, end, (int) Math.floor(east), height, (int) Math.floor(south), labelled));
    }

    /** The name in a leading {@code <Name>}, else "Chat". */
    public static String sender(String line) {
        Matcher name = Pattern.compile("^(?:\\[[^\\]]*\\]\\s*)*<(?:[^<>]*\\s)?([^<>\\s]{1,32})>").matcher(line);
        return name.find() ? clean(name.group(1)) : "Chat";
    }

    /** Without the characters the commands use to separate their parts. */
    private static String clean(String name) {
        String cleaned = name.replaceAll("\u00a7.|[\u00a7:,\\[\\]\"'\\\\]", "").trim();
        return cleaned.isEmpty() ? "Chat" : cleaned;
    }

    /** What Xaero's share links run: its add-waypoint screen, for the world you are in. */
    public static String xaeroCommand(String name, Found at) {
        String cleaned = clean(name);
        String symbol = cleaned.substring(0, cleaned.offsetByCodePoints(0, 1)).toUpperCase(java.util.Locale.ROOT);
        int color = Math.floorMod(at.x() * 31 + at.z(), 16);
        return "/xaero_waypoint_add:" + cleaned + ":" + symbol + ":" + at.x() + ":"
                + (at.y() == null ? "~" : String.valueOf(at.y())) + ":" + at.z() + ":" + color + ":false:0";
    }

    /** JourneyMap's command for its waypoint editor. */
    public static String journeyMapCommand(String name, Found at, String dimension) {
        return "/jmc wpedit [name:" + clean(name) + ", x:" + at.x() + (at.y() == null ? "" : ", y:" + at.y())
                + ", z:" + at.z() + ", dim:" + dimension + "]";
    }
}
