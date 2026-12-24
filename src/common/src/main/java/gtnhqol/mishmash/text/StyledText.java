package gtnhqol.mishmash.text;

import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.Settings;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.Unit;
import net.minecraft.util.FormattedCharSink;

/**
 * Player-typed styled text. Every string the game measures, wraps or draws with formatting goes through
 * {@code StringDecomposer.iterateFormatted}; where a string uses one of these codes, {@link #iterate} reads it instead.
 */
public final class StyledText {

    /** The thread that is measuring a text box, where codes count as the characters that were typed. */
    private static Thread readingAsTyped;

    private StyledText() {
    }

    public static <T> T asTyped(Supplier<T> read) {
        Thread before = readingAsTyped;
        readingAsTyped = Thread.currentThread();
        try {
            return read.get();
        } finally {
            readingAsTyped = before;
        }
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
        if (!settings.styledText || !((Object) current instanceof StyleFx) || readingAsTyped == Thread.currentThread()) return null;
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
