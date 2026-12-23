package gtnhqol.mishmash.f3;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** What one panel shows, and its size. */
public final class Contents {

    static final int ROW = 9;
    private static final int TITLE_PADDING = 3;
    private static final int FACT_PADDING = 5;
    private static final int FACT_LINE_GAP = 2;
    private static final int MINIMUM_VALUE = 32;
    private static final int TITLE_BAR = 0x90303030;
    private static final int BODY = 0x90505050;
    private static final int TITLE_TEXT = 0xFFFFFFFF;
    private static final int NAME_TEXT = 0xFFE0E0E0;
    private static final int VALUE_TEXT = 0xFFD0D0D0;
    private static final int LINE_TEXT = 0xFFE0E0E0;
    /** A panel shrinks only after its content has stayed smaller this long, so it does not jitter. */
    private static final int HOLD_TICKS = 40;

    public final Panel panel;
    private final List<String> names = new ArrayList<>();
    private final List<String> values = new ArrayList<>();
    private final List<String> lines = new ArrayList<>();

    private final List<List<FormattedCharSequence>> valueRows = new ArrayList<>();
    private final List<FormattedCharSequence> lineRows = new ArrayList<>();
    private int nameWidth;
    private int width;
    private int height;
    private int heldWidth;
    private int heldHeight;
    private int widthSince;
    private int heightSince;

    Contents(Panel panel) {
        this.panel = panel;
    }

    public void fact(String name, String value) {
        names.add(name);
        values.add(value);
    }

    public void line(String line) {
        lines.add(line);
    }

    public boolean isEmpty() {
        return names.isEmpty() && lines.isEmpty();
    }

    public int factCount() {
        return names.size();
    }

    public int lineCount() {
        return lines.size();
    }

    int width() {
        return heldWidth;
    }

    int height() {
        return heldHeight;
    }

    void clear() {
        names.clear();
        values.clear();
        lines.clear();
    }

    /** Wraps to {@code budget} and works out the size. */
    void measure(Font font, int budget, int tick, boolean resized) {
        valueRows.clear();
        lineRows.clear();
        width = 0;
        nameWidth = 0;
        int rows = 0;
        for (String name : names) nameWidth = Math.max(nameWidth, font.width(name));
        int valueBudget = Math.max(budget - nameWidth - FACT_PADDING, MINIMUM_VALUE);
        for (String value : values) {
            List<FormattedCharSequence> wrapped = wrap(font, value, valueBudget);
            valueRows.add(wrapped);
            rows += wrapped.size();
            for (FormattedCharSequence row : wrapped) width = Math.max(width, nameWidth + FACT_PADDING + font.width(row));
        }
        for (String line : lines) {
            for (FormattedCharSequence row : wrap(font, line, budget)) {
                lineRows.add(row);
                rows++;
                width = Math.max(width, font.width(row));
            }
        }
        height = rows * ROW;
        if (panel.titleKey() != null) {
            width = Math.max(width, font.width(I18n.get(panel.titleKey())) + TITLE_PADDING);
            height += ROW;
        }
        if (!names.isEmpty() && !lines.isEmpty()) height += FACT_LINE_GAP;

        boolean free = resized || isEmpty();
        if (free || width >= heldWidth || tick - widthSince >= HOLD_TICKS) {
            heldWidth = width;
            widthSince = tick;
        }
        if (free || height >= heldHeight || tick - heightSince >= HOLD_TICKS) {
            heldHeight = height;
            heightSince = tick;
        }
    }

    private static List<FormattedCharSequence> wrap(Font font, String text, int budget) {
        if (font.width(text) <= budget) return List.of(Component.literal(text).getVisualOrderText());
        return font.split(Component.literal(text), budget);
    }

    void drawBackground(Canvas canvas, int left, int top, int side, int screenWidth) {
        int body = top;
        if (panel.titleKey() != null) {
            canvas.fill(left - 1, top - 1, left + heldWidth + 1, top + ROW - 1, TITLE_BAR);
            body += ROW;
        }
        canvas.fill(left - 1, body - 1, left + heldWidth + 1, top + heldHeight + 1, BODY);
        if (panel.accent() >= 0) {
            int x = side == Panel.LEFT ? 0 : screenWidth - 1;
            canvas.fill(x, top - 1, x + 1, top + heldHeight + 1, 0xFF000000 | panel.accent());
        }
    }

    void drawText(Canvas canvas, Font font, int left, int top) {
        int y = top;
        if (panel.titleKey() != null) {
            canvas.text(font, Component.translatable(panel.titleKey()).getVisualOrderText(), left + TITLE_PADDING, y,
                    TITLE_TEXT);
            y += ROW;
        }
        for (int i = 0; i < valueRows.size(); i++) {
            String label = names.get(i) + ":";
            canvas.text(font, Component.literal(label).getVisualOrderText(), left + nameWidth - font.width(names.get(i)), y,
                    NAME_TEXT);
            for (FormattedCharSequence row : valueRows.get(i)) {
                canvas.text(font, row, left + nameWidth + FACT_PADDING, y, VALUE_TEXT);
                y += ROW;
            }
        }
        if (!names.isEmpty() && !lines.isEmpty()) y += FACT_LINE_GAP;
        for (FormattedCharSequence row : lineRows) {
            canvas.text(font, row, left, y, LINE_TEXT);
            y += ROW;
        }
    }
}
