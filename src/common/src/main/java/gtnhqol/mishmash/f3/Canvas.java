package gtnhqol.mishmash.f3;

import net.minecraft.client.gui.Font;
//#if <=1.21.1
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import net.minecraft.util.FormattedCharSequence;

/** The few drawing calls the panels need, under each version's names. */
public final class Canvas {

    //#if <=1.21.1
    private final GuiGraphics graphics;

    public Canvas(GuiGraphics graphics) {
    //#else
    private final GuiGraphicsExtractor graphics;

    public Canvas(GuiGraphicsExtractor graphics) {
    //#endif
        this.graphics = graphics;
    }

    void fill(int x1, int y1, int x2, int y2, int color) {
        graphics.fill(x1, y1, x2, y2, color);
    }

    /** Without a shadow, as the game draws debug text. */
    void text(Font font, FormattedCharSequence text, int x, int y, int color) {
        //#if <=1.21.1
        graphics.drawString(font, text, x, y, color, false);
        //#else
        graphics.text(font, text, x, y, color, false);
        //#endif
    }

    void push(float scale) {
        //#if <=1.21.1
        graphics.pose().pushPose();
        graphics.pose().scale(scale, scale, 1F);
        //#else
        graphics.pose().pushMatrix();
        graphics.pose().scale(scale, scale);
        //#endif
    }

    void pop() {
        //#if <=1.21.1
        graphics.pose().popPose();
        //#else
        graphics.pose().popMatrix();
        //#endif
    }
}
