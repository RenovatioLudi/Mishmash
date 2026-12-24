package gtnhqol.mishmash.waypoints;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Finds coordinates in a line of chat, and writes the command each map mod runs from its own chat links. */
public final class ChatCoordinates {

    private static final int FARTHEST = 30_000_000;
    /** Longer lines are left alone. A player's message is 256 characters at most. */
    private static final int LONGEST_LINE = 4096;
    private static final String NUMBER = "(-?\\d{1,8}(?:\\.\\d+)?)";
    // every run of spaces is bounded, so that a line from a server cannot make these slow
    private static final String GAP = "\\s{0,4}";
    private static final String LABEL = GAP + "[:=]?" + GAP;
    private static final String AFTER = GAP + "[,;/]?" + GAP;
    private static final String SEPARATOR = "(?:" + GAP + "," + GAP + "|\\s{1,4})";
    private static final Pattern LABELLED = Pattern.compile("(?i)(?<![\\w])x" + LABEL + NUMBER + AFTER
            + "(?:y" + LABEL + NUMBER + AFTER + ")?z" + LABEL + NUMBER + "(?![\\w])");
    private static final Pattern PLAIN = Pattern.compile("(?<![\\w.\\-/#$\u20ac\u00a3])(?<!\\d[:,])" + NUMBER
            + SEPARATOR + NUMBER + SEPARATOR + NUMBER + "(?![\\w:/%]|[.,]?\\d)");
    /** An amount such as 12,500,000, not three coordinates. */
    private static final Pattern AMOUNT = Pattern.compile("-?\\d{1,3}(?:,\\d{3}){2}");
    /** Section-sign codes and the & codes of Mishmash's styled text. */
    private static final Pattern CODE =
            Pattern.compile("\u00a7.|(?<!\\\\)&(?:#[0-9a-fA-F]{6}|[0-9a-fk-orA-FK-ORgqzvu])");
    private static final Pattern SECTION_CODES =
            Pattern.compile("\u00a7x(?:\u00a7[0-9a-fA-F]){6}|\u00a7[0-9a-fk-orA-FK-OR]");
    private static final Pattern ALL_CODES = Pattern.compile(SECTION_CODES.pattern()
            + "|(?<!\\\\)&(?:g&#[0-9a-fA-F]{6}&#[0-9a-fA-F]{6}|u&#[0-9a-fA-F]{6}|#[0-9a-fA-F]{6}"
            + "|[0-9a-fk-orA-FK-ORqzvu])");
    private static final Pattern SENDER =
            Pattern.compile("^(?:\\[[^\\]]{0,40}\\]\\s{0,4}){0,4}<(?:[^<>]{0,60}\\s)?([^<>\\s]{1,32})>");
    /** The bracketed form JourneyMap links by itself. */
    private static final Pattern JOURNEYMAP_FORM = Pattern.compile(
            "(?i)x\\s*:\\s*-?\\d+\\s*,\\s*(?:y\\s*:\\s*-?\\d+\\s*,\\s*)?z\\s*:\\s*-?\\d+");

    private ChatCoordinates() {
    }

    /** Coordinates at {@code start} to {@code end} of the line. {@code y} is null when the line gives none. */
    public record Found(int start, int end, int x, Integer y, int z, boolean labelled) {
    }

    /** The line without its colour codes, and where each of its characters was. */
    private record Bare(String text, int[] at) {
    }

    private static Bare bare(String line) {
        StringBuilder text = new StringBuilder(line.length());
        int[] at = new int[line.length()];
        Matcher code = CODE.matcher(line);
        int from = 0;
        while (from <= line.length()) {
            boolean more = code.find();
            int to = more ? code.start() : line.length();
            for (int i = from; i < to; i++) {
                at[text.length()] = i;
                text.append(line.charAt(i));
            }
            if (!more) break;
            from = code.end();
        }
        return new Bare(text.toString(), at);
    }

    public static List<Found> find(String line) {
        List<Found> found = new ArrayList<>();
        if (line.length() > LONGEST_LINE) return found;
        Bare bare = bare(line);
        Matcher labelled = LABELLED.matcher(bare.text());
        while (labelled.find()) {
            add(found, labelled.start(), labelled.end(), labelled.group(1), labelled.group(2), labelled.group(3), true);
        }
        Matcher plain = PLAIN.matcher(bare.text());
        while (plain.find()) {
            if (AMOUNT.matcher(plain.group()).matches() || numberBefore(bare.text(), plain.start())
                    || numberAfter(bare.text(), plain.end())) continue;
            add(found, plain.start(), plain.end(), plain.group(1), plain.group(2), plain.group(3), false);
        }
        found.sort(Comparator.comparingInt(Found::start));
        found.replaceAll(in -> new Found(bare.at()[in.start()], bare.at()[in.end() - 1] + 1,
                in.x(), in.y(), in.z(), in.labelled()));
        return found;
    }

    // more numbers on either side make it a list of something else
    private static boolean numberBefore(String text, int start) {
        int i = start;
        while (i > 0 && separates(text.charAt(i - 1))) i--;
        return i < start && i > 0 && Character.isDigit(text.charAt(i - 1));
    }

    private static boolean numberAfter(String text, int end) {
        int i = end;
        while (i < text.length() && separates(text.charAt(i))) i++;
        if (i == end) return false;
        if (i < text.length() && text.charAt(i) == '-') i++;
        return i < text.length() && Character.isDigit(text.charAt(i));
    }

    private static boolean separates(char c) {
        return c == ',' || Character.isWhitespace(c);
    }

    /** Whether JourneyMap makes these clickable itself. */
    public static boolean journeyMapLinks(String line, Found at) {
        int open = line.lastIndexOf('[', at.start());
        return open >= 0 && line.indexOf(']', open) >= at.end()
                && JOURNEYMAP_FORM.matcher(line.substring(at.start(), at.end())).matches();
    }

    /**
     * The codes still in force after {@code text}, given those in force before it, so that a line cut in two keeps its
     * colours.
     *
     * @param ampersand whether & codes colour text here; if not, they are ordinary characters
     */
    public static String codesAfter(String codes, String text, boolean ampersand) {
        Matcher code = (ampersand ? ALL_CODES : SECTION_CODES).matcher(text);
        String now = codes;
        while (code.find()) {
            String token = code.group();
            // a colour, a gradient, a rainbow or a reset ends what came before
            boolean restarts = "0123456789abcdefrxgq#".indexOf(Character.toLowerCase(token.charAt(1))) >= 0;
            now = (restarts ? "" : now) + token;
        }
        return now;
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
        String start = bare(line.substring(0, Math.min(line.length(), 200))).text();
        Matcher name = SENDER.matcher(start);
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

    /** JourneyMap's command for its waypoint editor. Without a dimension it takes the one you are in. */
    public static String journeyMapCommand(String name, Found at) {
        return "/jmc wpedit [name:" + clean(name) + ", x:" + at.x() + (at.y() == null ? "" : ", y:" + at.y())
                + ", z:" + at.z() + "]";
    }
}
