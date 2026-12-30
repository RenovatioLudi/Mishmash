package gtnhqol.mishmash.text;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.StringDecomposer;

/**
 * Measuring in a text box whose value holds codes, as it is drawn: a piece of the value counts what it shows within the
 * whole, so a bold code that is scrolled out or on the other side of the cursor still widens its letters. The game's own
 * cutting by width reads strings as typed, so it is done here too.
 */
public final class BoxText {

    private record Glyph(int index, int width) {
    }

    private BoxText() {
    }

    /** Where {@code piece} starts in {@code value}, the box's first shown position first; -1 if it is no piece of it. */
    public static int start(String value, int shownFrom, String piece) {
        if (value.startsWith(piece, shownFrom)) return shownFrom;
        return value.startsWith(piece) ? 0 : -1;
    }

    public static int width(Font font, String value, int from, String piece) {
        int width = 0;
        for (Glyph glyph : glyphs(font, value, from, piece)) width += glyph.width;
        return width;
    }

    /** The start of {@code piece} that fits in {@code max} pixels, codes and all. */
    public static String head(Font font, String value, int from, String piece, int max) {
        int width = 0;
        for (Glyph glyph : glyphs(font, value, from, piece)) {
            width += glyph.width;
            if (width > max) return piece.substring(0, glyph.index);
        }
        return piece;
    }

    /** The end of {@code piece} that fits in {@code max} pixels. */
    public static String tail(Font font, String value, int from, String piece, int max) {
        List<Glyph> glyphs = glyphs(font, value, from, piece);
        int width = 0;
        for (int i = glyphs.size() - 1; i >= 0; i--) {
            width += glyphs.get(i).width;
            if (width > max) return i + 1 < glyphs.size() ? piece.substring(glyphs.get(i + 1).index) : "";
        }
        return piece;
    }

    private static List<Glyph> glyphs(Font font, String value, int from, String piece) {
        int to = from + piece.length();
        List<Glyph> glyphs = new ArrayList<>();
        StringDecomposer.iterateFormatted(value, Style.EMPTY, (index, style, codePoint) -> {
            if (index >= from && index < to) {
                glyphs.add(new Glyph(index - from, font.width(FormattedCharSequence.codepoint(codePoint, style))));
            }
            return true;
        });
        return glyphs;
    }
}
