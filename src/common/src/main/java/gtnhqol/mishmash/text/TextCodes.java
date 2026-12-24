package gtnhqol.mishmash.text;

/**
 * The formatting codes GT New Horizons players type, as Angelica reads them. Nothing here touches the game, so it can be
 * tested on its own.
 *
 * <p>{@code &} codes become section codes first ({@code &#RRGGBB} becomes {@code §x§R§R§G§G§B§B}); {@code \&} is a plain
 * ampersand. The converted text remembers where each character came from, because the game breaks lines by position in
 * the text as written.
 */
public final class TextCodes {

    public static final char SECTION = '§';
    private static final String SINGLE = "0123456789abcdefklmnorqzvu";
    private static final int HEX_LENGTH = 14;

    public enum Kind {
        NONE, HEX, COLOR, OBFUSCATED, BOLD, STRIKETHROUGH, UNDERLINE, ITALIC, RESET,
        RAINBOW, WAVE, UPSIDE_DOWN, SHADOW_TOGGLE, SHADOW_COLOR, GRADIENT
    }

    /** One code. {@code extra} counts the characters it takes beyond the section sign and its letter. */
    public record Code(Kind kind, int extra, char letter, int rgb, int rgbTo) {
    }

    /** Which codes are switched on. */
    public record Options(boolean ampersand, boolean rgb, boolean gradient, boolean rainbow, boolean wave,
            boolean upsideDown, boolean shadow) {
        public static final Options ALL = new Options(true, true, true, true, true, true, true);
    }

    /** Converted text; {@code source[i]} is the position of {@code text.charAt(i)} in the string as written. */
    public record Converted(String text, int[] source) {
    }

    private static final int[] RAINBOW = new int[24];

    static {
        for (int i = 0; i < RAINBOW.length; i++) RAINBOW[i] = hue(i * 15F);
    }

    private TextCodes() {
    }

    /** Whether the game's own reading of {@code s} would differ from ours. */
    public static boolean needsParsing(String s, int start, boolean ampersand) {
        if (ampersand && s.indexOf('&', start) >= 0) return true;
        for (int i = s.indexOf(SECTION, start); i >= 0 && i + 1 < s.length(); i = s.indexOf(SECTION, i + 1)) {
            if ("xgqzvu".indexOf(Character.toLowerCase(s.charAt(i + 1))) >= 0) return true;
        }
        return false;
    }

    public static Converted convert(String s, int start, boolean ampersand) {
        int length = s.length();
        StringBuilder out = new StringBuilder(length - start + 16);
        // &#RRGGBB grows from 8 characters to 14
        int[] source = new int[(length - start) * 2 + 16];
        int i = start;
        while (i < length) {
            char c = s.charAt(i);
            if (ampersand && c == '&' && i + 1 < length) {
                if (i > start && s.charAt(i - 1) == '\\') {
                    out.setLength(out.length() - 1);
                    // the pair starts at the backslash, so a line cut there does not leave it behind
                    put(out, source, '&', i - 1);
                    i++;
                    continue;
                }
                char next = s.charAt(i + 1);
                if (next == '#' && i + 7 < length && isHex(s, i + 2, 6)) {
                    put(out, source, SECTION, i);
                    put(out, source, 'x', i + 1);
                    for (int k = 2; k <= 7; k++) {
                        put(out, source, SECTION, i + k);
                        put(out, source, s.charAt(i + k), i + k);
                    }
                    i += 8;
                    continue;
                }
                boolean gradient = Character.toLowerCase(next) == 'g' && i + 17 < length
                        && s.charAt(i + 2) == '&' && s.charAt(i + 3) == '#' && isHex(s, i + 4, 6)
                        && s.charAt(i + 10) == '&' && s.charAt(i + 11) == '#' && isHex(s, i + 12, 6);
                if (gradient || SINGLE.indexOf(Character.toLowerCase(next)) >= 0) {
                    put(out, source, SECTION, i);
                    put(out, source, next, i + 1);
                    i += 2;
                    continue;
                }
            }
            put(out, source, c, i);
            i++;
        }
        return new Converted(out.toString(), source);
    }

    private static void put(StringBuilder out, int[] source, char c, int from) {
        source[out.length()] = from;
        out.append(c);
    }

    private static boolean isHex(String s, int from, int count) {
        for (int i = from; i < from + count; i++) {
            if (Character.digit(s.charAt(i), 16) < 0) return false;
        }
        return true;
    }

    /** The colour of the {@code §x} sequence starting at {@code at}, or -1. */
    private static int sectionHex(String s, int at) {
        if (at + HEX_LENGTH > s.length() || s.charAt(at) != SECTION || Character.toLowerCase(s.charAt(at + 1)) != 'x') {
            return -1;
        }
        return pairs(s, at + 2);
    }

    private static int pairs(String s, int at) {
        if (at + 12 > s.length()) return -1;
        int rgb = 0;
        for (int i = 0; i < 6; i++) {
            if (s.charAt(at + i * 2) != SECTION) return -1;
            int digit = Character.digit(s.charAt(at + i * 2 + 1), 16);
            if (digit < 0) return -1;
            rgb = rgb << 4 | digit;
        }
        return rgb;
    }

    /** The code whose letter is at {@code at}. A code that is switched off is consumed and does nothing. */
    public static Code parse(String s, int at, Options options) {
        char letter = Character.toLowerCase(s.charAt(at));
        if (letter >= '0' && letter <= '9' || letter >= 'a' && letter <= 'f') return code(Kind.COLOR, letter);
        switch (letter) {
            case 'k': return code(Kind.OBFUSCATED, letter);
            case 'l': return code(Kind.BOLD, letter);
            case 'm': return code(Kind.STRIKETHROUGH, letter);
            case 'n': return code(Kind.UNDERLINE, letter);
            case 'o': return code(Kind.ITALIC, letter);
            case 'r': return code(Kind.RESET, letter);
            case 'q': return code(options.rainbow() ? Kind.RAINBOW : Kind.NONE, letter);
            case 'z': return code(options.wave() ? Kind.WAVE : Kind.NONE, letter);
            case 'v': return code(options.upsideDown() ? Kind.UPSIDE_DOWN : Kind.NONE, letter);
            case 'x': {
                int rgb = pairs(s, at + 1);
                if (rgb < 0) return code(Kind.NONE, letter);
                // switched off, the digits are still part of the code and must not be read as colours of their own
                return options.rgb() ? new Code(Kind.HEX, 12, letter, rgb, 0) : skip(12, letter);
            }
            case 'u': {
                int rgb = sectionHex(s, at + 1);
                if (!options.shadow()) return rgb < 0 ? code(Kind.NONE, letter) : skip(HEX_LENGTH, letter);
                return rgb < 0 ? code(Kind.SHADOW_TOGGLE, letter) : new Code(Kind.SHADOW_COLOR, HEX_LENGTH, letter, rgb, 0);
            }
            case 'g': {
                int from = sectionHex(s, at + 1);
                int to = sectionHex(s, at + 1 + HEX_LENGTH);
                if (from < 0 || to < 0) return code(Kind.NONE, letter);
                return options.gradient() ? new Code(Kind.GRADIENT, HEX_LENGTH * 2, letter, from, to)
                        : skip(HEX_LENGTH * 2, letter);
            }
            default: return code(Kind.NONE, letter);
        }
    }

    /** A switched-off code that takes {@code extra} characters with it. */
    private static Code skip(int extra, char letter) {
        return new Code(Kind.NONE, extra, letter, 0, 0);
    }

    private static Code code(Kind kind, char letter) {
        return new Code(kind, 0, letter, 0, 0);
    }

    /**
     * How many characters a gradient starting at {@code from} spreads over: everything up to the next colour. Spaces
     * count here although they are not coloured, as in Angelica, so a gradient over words stops short of its end colour.
     */
    public static int gradientLength(String s, int from, Options options) {
        int count = 0;
        for (int i = from; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == SECTION && i + 1 < s.length()) {
                Code code = parse(s, i + 1, options);
                Kind kind = code.kind();
                if (kind == Kind.HEX || kind == Kind.COLOR || kind == Kind.RAINBOW || kind == Kind.GRADIENT
                        || kind == Kind.RESET) {
                    break;
                }
                i += 1 + code.extra();
            } else {
                if (Character.isHighSurrogate(c) && i + 1 < s.length() && Character.isLowSurrogate(s.charAt(i + 1))) i++;
                count++;
            }
        }
        return Math.max(count, 1);
    }

    /**
     * For a chat message before it is cut into lines: {@code s} with a colour of its own in front of every character of
     * each gradient, spaces too. Hodgepodge does this in 1.7.10 so a wrapped message stays one gradient, which is why a
     * gradient in chat, unlike elsewhere, does reach its end colour. Returns {@code s} itself if there is none.
     */
    public static String spreadGradients(String s, Options options) {
        // the colours are written as hex codes, which do nothing while those are switched off
        if (!options.gradient() || !options.rgb()) return s;
        String text = convert(s, 0, options.ampersand()).text();
        StringBuilder out = new StringBuilder(text.length() * 2);
        boolean spread = false;
        int rgbFrom = 0;
        int rgbTo = 0;
        int index = 0;
        int length = 0; // 0 outside a gradient
        for (int i = 0; i < text.length(); ) {
            char c = text.charAt(i);
            if (c == SECTION && i + 1 < text.length()) {
                Code code = parse(text, i + 1, options);
                int end = Math.min(i + 2 + code.extra(), text.length());
                Kind kind = code.kind();
                if (kind == Kind.GRADIENT) {
                    rgbFrom = code.rgb();
                    rgbTo = code.rgbTo();
                    index = 0;
                    length = gradientLength(text, end, options);
                    spread = true;
                } else {
                    if (kind == Kind.HEX || kind == Kind.COLOR || kind == Kind.RAINBOW || kind == Kind.RESET) length = 0;
                    out.append(text, i, end);
                }
                i = end;
            } else {
                int end = i + Character.charCount(text.codePointAt(i));
                if (length > 0) appendHex(out, gradient(rgbFrom, rgbTo, index++, length));
                // a literal & must not turn into a code when this is read again
                if (options.ampersand() && c == '&') out.append('\\');
                out.append(text, i, end);
                i = end;
            }
        }
        return spread ? out.toString() : s;
    }

    private static void appendHex(StringBuilder out, int rgb) {
        out.append(SECTION).append('x');
        for (int shift = 20; shift >= 0; shift -= 4) out.append(SECTION).append(Character.forDigit(rgb >> shift & 15, 16));
    }

    public static int rainbow(int index) {
        return RAINBOW[index % RAINBOW.length];
    }

    public static int gradient(int from, int to, int index, int length) {
        float t = length > 1 ? Math.min(index * (1F / (length - 1)), 1F) : 0F;
        return channel(from, to, t, 16) | channel(from, to, t, 8) | channel(from, to, t, 0);
    }

    private static int channel(int from, int to, float t, int shift) {
        return (int) ((from >> shift & 0xFF) * (1 - t) + (to >> shift & 0xFF) * t) << shift;
    }

    /** A fully saturated colour of the given hue in degrees. */
    private static int hue(float degrees) {
        int sector = (int) (degrees / 60F) % 6;
        float f = degrees / 60F - (int) (degrees / 60F);
        int up = (int) (f * 255);
        int down = (int) ((1 - f) * 255);
        return switch (sector) {
            case 0 -> 0xFF0000 | up << 8;
            case 1 -> down << 16 | 0x00FF00;
            case 2 -> 0x00FF00 | up;
            case 3 -> down << 8 | 0x0000FF;
            case 4 -> up << 16 | 0x0000FF;
            default -> 0xFF0000 | down;
        };
    }
}
