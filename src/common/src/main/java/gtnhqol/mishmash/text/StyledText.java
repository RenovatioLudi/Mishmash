package gtnhqol.mishmash.text;

import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.Settings;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.Unit;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.util.StringDecomposer;

/**
 * Player-typed styled text. Every string the game measures, wraps or draws with formatting goes through
 * {@code StringDecomposer.iterateFormatted}; where a string uses one of these codes, {@link #iterate} reads it instead.
 */
public final class StyledText {

    /** Whether {@code text} holds anything the game's own reading would not apply. */
    public static boolean hasCodes(String text) {
        Settings settings = Mishmash.settings;
        return settings.styledText && TextCodes.needsParsing(text, 0, settings.textAmpersandCodes);
    }

    /**
     * What a text box draws for {@code part}, the piece of its {@code value} starting at {@code from} (it draws the
     * text before and after the cursor separately): the piece as it looks in the whole value, so codes on one side of
     * the cursor still hold on the other. {@code shown} is what the box would draw; one that shows something else than
     * what was typed, such as a masked password, is left alone.
     */
    public static FormattedCharSequence preview(String value, int from, String part, FormattedCharSequence shown) {
        if (!hasCodes(value) || !value.startsWith(part, from)) {
            return shown;
        }
        StringBuilder seen = new StringBuilder();
        List<Style> own = new ArrayList<>(); // the box's style for each char, such as a command's colours
        shown.accept((index, style, codePoint) -> {
            seen.appendCodePoint(codePoint);
            for (int i = 0; i < Character.charCount(codePoint); i++) own.add(style);
            return true;
        });
        if (!seen.toString().equals(part)) return shown;
        int to = from + part.length();
        return sink -> StringDecomposer.iterateFormatted(value, Style.EMPTY, (index, style, codePoint) -> {
            if (index < from || index >= to) return true;
            // where no code gives a colour, the box's own stays
            Style base = own.get(index - from);
            Style out = style.getColor() == null && base.getColor() != null ? style.withColor(base.getColor()) : style;
            return sink.accept(index - from, out, codePoint);
        });
    }

    // the settings are read as they are used, so a change on the config screen applies at once
    public static float waveAmplitude() {
        return (float) Mishmash.settings.textWaveAmplitude;
    }

    /**
     * Like the game's method from {@code start}: null when the string needs nothing extra, so the game should read it
     * itself, else the game method's result.
     */
    public static Boolean iterate(String text, int start, Style current, Style reset, FormattedCharSink sink) {
        Settings settings = Mishmash.settings;
        // the second test is for a game where the Style mixin did not apply
        if (!settings.styledText || !((Object) current instanceof StyleFx)) return null;
        TextFx carried = StyleFx.of(current);
        if (carried == null && !TextCodes.needsParsing(text, start, settings.textAmpersandCodes)) return null;
        TextCodes.Options codes = options(settings);
        TextCodes.Converted converted = TextCodes.convert(text, start, codes.ampersand());
        return new Run(converted, plain(current), plain(reset), carried, codes, sink).run();
    }

    /** A chat message on its way to being cut into lines, its gradients spread over its characters. */
    public static FormattedText spreadChatGradients(FormattedText message) {
        Settings settings = Mishmash.settings;
        // the second test is for a game where the Style mixin did not apply, which would show the codes
        if (!settings.styledText || !((Object) Style.EMPTY instanceof StyleFx)) return message;
        TextCodes.Options codes = options(settings);
        List<FormattedText> parts = new ArrayList<>();
        boolean[] spread = new boolean[1];
        FormattedText.StyledContentConsumer<Unit> read = (style, string) -> {
            String out = TextCodes.spreadGradients(string, codes);
            spread[0] |= !out.equals(string);
            parts.add(FormattedText.of(out, style));
            return Optional.empty();
        };
        //#if >=26.4
        message.visitWithoutResult(read, Style.EMPTY);
        //#else
        message.visit(read, Style.EMPTY);
        //#endif
        return spread[0] ? FormattedText.composite(parts) : message;
    }

    private static TextCodes.Options options(Settings settings) {
        return new TextCodes.Options(settings.textAmpersandCodes, settings.textRgbColors, settings.textGradients,
                settings.textRainbow, settings.textWave, settings.textUpsideDown, settings.textShadow);
    }

    private static Style plain(Style style) {
        return StyleFx.of(style) == null ? style : ((StyleFx) (Object) style).mishmash$withFx(null);
    }

    /** The reading of one string. */
    private static final class Run {
        private final String text;
        private final int[] source;
        private final Style reset;
        private final TextCodes.Options codes;
        private final FormattedCharSink sink;

        private Style style;
        private boolean rainbow;
        private int gradientFrom = -1;
        private int gradientTo;
        private int gradientLength;
        private int rainbowIndex;
        private int gradientIndex;
        private boolean wave;
        private boolean upsideDown;
        private boolean shadow;
        private int shadowRgb = -1;
        /** The rainbow or gradient colour of the last character, or -1. */
        private int colour = -1;
        private int index;

        Run(TextCodes.Converted converted, Style current, Style reset, TextFx carried, TextCodes.Options codes,
                FormattedCharSink sink) {
            this.text = converted.text();
            this.source = converted.source();
            this.style = current;
            this.reset = reset;
            this.codes = codes;
            this.sink = sink;
            if (carried != null) {
                rainbow = carried.rainbow();
                gradientFrom = carried.gradientFrom();
                gradientTo = carried.gradientTo();
                if (gradientFrom >= 0) gradientLength = TextCodes.gradientLength(text, 0, codes);
                wave = carried.wave();
                upsideDown = carried.upsideDown();
                shadow = carried.shadow();
                shadowRgb = carried.shadowRgb();
            }
        }

        boolean run() {
            int length = text.length();
            for (int i = 0; i < length; i++) {
                char c = text.charAt(i);
                if (c == TextCodes.SECTION) {
                    if (i + 1 >= length) break;
                    TextCodes.Code code = TextCodes.parse(text, i + 1, codes);
                    i += 1 + code.extra();
                    apply(code, i + 1);
                } else if (Character.isHighSurrogate(c)) {
                    if (i + 1 >= length) return emit(source[i], 0xFFFD);
                    char low = text.charAt(i + 1);
                    if (!Character.isLowSurrogate(low)) {
                        if (!emit(source[i], 0xFFFD)) return false;
                    } else {
                        if (!emit(source[i], Character.toCodePoint(c, low))) return false;
                        i++;
                    }
                } else if (!emit(source[i], Character.isSurrogate(c) ? 0xFFFD : c)) {
                    return false;
                }
            }
            return true;
        }

        private void apply(TextCodes.Code code, int after) {
            switch (code.kind()) {
                case COLOR -> {
                    endColourRuns();
                    style = style.applyLegacyFormat(ChatFormatting.getByCode(code.letter()));
                }
                case HEX -> {
                    endColourRuns();
                    style = style.withColor(TextColor.fromRgb(code.rgb()));
                }
                case OBFUSCATED, BOLD, STRIKETHROUGH, UNDERLINE, ITALIC ->
                        style = style.applyLegacyFormat(ChatFormatting.getByCode(code.letter()));
                case RAINBOW -> {
                    endColourRuns();
                    rainbow = true;
                    rainbowIndex = 0;
                }
                case GRADIENT -> {
                    endColourRuns();
                    gradientFrom = code.rgb();
                    gradientTo = code.rgbTo();
                    gradientIndex = 0;
                    gradientLength = TextCodes.gradientLength(text, after, codes);
                }
                case WAVE -> wave = !wave;
                case UPSIDE_DOWN -> upsideDown = !upsideDown;
                case SHADOW_TOGGLE -> {
                    shadow = !shadow;
                    if (!shadow) shadowRgb = -1;
                }
                case SHADOW_COLOR -> {
                    shadow = true;
                    shadowRgb = code.rgb();
                }
                case RESET -> {
                    endColourRuns();
                    style = reset;
                    wave = false;
                    upsideDown = false;
                    shadow = false;
                    shadowRgb = -1;
                }
                case NONE -> { }
            }
        }

        private void endColourRuns() {
            rainbow = false;
            gradientFrom = -1;
            colour = -1;
        }

        private boolean emit(int position, int codePoint) {
            index++;
            boolean space = codePoint == ' ' || codePoint == 0xA0 || codePoint == 0x202F;
            if (!space) {
                if (rainbow) colour = TextCodes.rainbow(rainbowIndex++);
                if (gradientFrom >= 0) {
                    colour = TextCodes.gradient(gradientFrom, gradientTo, gradientIndex++, gradientLength);
                }
            }
            Style out = colour < 0 ? style : style.withColor(TextColor.fromRgb(colour));
            if (rainbow || gradientFrom >= 0 || wave || upsideDown || shadow) {
                out = ((StyleFx) (Object) out).mishmash$withFx(new TextFx(rainbow, gradientFrom, gradientTo, wave,
                        upsideDown, shadow, shadowRgb, index));
            }
            return sink.accept(position, out, codePoint);
        }
    }
}
