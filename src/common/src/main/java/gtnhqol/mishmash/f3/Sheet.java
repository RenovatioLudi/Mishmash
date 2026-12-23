package gtnhqol.mishmash.f3;

import gtnhqol.mishmash.Mishmash;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;

/** The panels of one screen: fill them, then draw them. */
public final class Sheet {

    private static final int BUDGET_INSET = 8;

    private final Map<Panel, Contents> panels = new LinkedHashMap<>();
    private final List<Contents> shown = new ArrayList<>();
    private final Layout layout = new Layout();
    private int lastWidth;
    private int lastHeight;
    private boolean lastOneColumn;

    public Contents panel(Panel panel) {
        return panels.computeIfAbsent(panel, Contents::new);
    }

    public void clear() {
        for (Contents contents : panels.values()) contents.clear();
    }

    /**
     * Draws everything that has content. {@code leftReserve} and {@code rightReserve} are the heights at the bottom that
     * the charts take, in GUI pixels; {@code oneColumn} is used when only the always-shown entries are on screen.
     */
    public void draw(Canvas canvas, int leftReserve, int rightReserve, boolean oneColumn) {
        Minecraft mc = Minecraft.getInstance();
        //#if <=1.21.1
        int guiScale = (int) mc.getWindow().getGuiScale();
        //#else
        int guiScale = mc.getWindow().getGuiScale();
        //#endif
        int scale = Scale.resolve(Mishmash.settings.f3Scale, guiScale, mc.getWindow().getWidth(),
                mc.getWindow().getHeight());
        float factor = scale / (float) guiScale;
        int width = Math.round(mc.getWindow().getGuiScaledWidth() / factor);
        int height = Math.round(mc.getWindow().getGuiScaledHeight() / factor);
        place(canvas, width, height, factor, leftReserve, rightReserve, oneColumn);
    }

    //#if >=26.3
    /** For a screen the game has already scaled to its own F3 text size, {@code width} by {@code height} units. */
    public void drawScaled(Canvas canvas, int width, int height, int leftReserve, int rightReserve,
            boolean oneColumn) {
        place(canvas, width, height, 1F, leftReserve, rightReserve, oneColumn);
    }
    //#endif

    private void place(Canvas canvas, int width, int height, float factor, int leftReserve, int rightReserve,
            boolean oneColumn) {
        Minecraft mc = Minecraft.getInstance();
        // switching between F3 and the always-shown entries also drops the held panel sizes
        boolean resized = width != lastWidth || height != lastHeight || oneColumn != lastOneColumn;
        lastWidth = width;
        lastHeight = height;
        lastOneColumn = oneColumn;

        int tick = (int) (System.nanoTime() / 50_000_000L);
        shown.clear();
        for (Contents contents : panels.values()) {
            contents.measure(mc.font, width / 2 - BUDGET_INSET, tick, resized);
            if (!contents.isEmpty()) shown.add(contents);
        }
        if (shown.isEmpty()) return;
        shown.sort(Comparator.comparingInt((Contents c) -> c.panel.order()));

        int count = shown.size();
        int[] heights = new int[count];
        int[] homes = new int[count];
        int[] sides = new int[count];
        int[] tops = new int[count];
        int priority = -1;
        for (int i = 0; i < count; i++) {
            Contents contents = shown.get(i);
            heights[i] = contents.height();
            homes[i] = contents.panel.side();
            if (contents.panel.equals(Panel.PRIORITY)) priority = i;
        }
        layout.assign(heights, homes, priority, height - Math.round(leftReserve / factor),
                height - Math.round(rightReserve / factor), oneColumn, sides, tops);

        if (factor != 1F) canvas.push(factor);
        int[] lefts = new int[count];
        for (int i = 0; i < count; i++) {
            if (sides[i] < 0) continue;
            lefts[i] = sides[i] == Panel.LEFT ? 3 : width - 3 - shown.get(i).width();
            shown.get(i).drawBackground(canvas, lefts[i], tops[i], sides[i], width);
        }
        for (int i = 0; i < count; i++) {
            if (sides[i] >= 0) shown.get(i).drawText(canvas, mc.font, lefts[i], tops[i]);
        }
        if (factor != 1F) canvas.pop();
    }
}
