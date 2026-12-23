package gtnhqol.mishmash.tabfaces.client;

import net.minecraft.client.gui.Font;
//#if <=1.21.1
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.resources.ResourceLocation;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.resources.Identifier;
//#endif
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
//#if <=1.21.1
import net.minecraft.client.renderer.MultiBufferSource;
//#endif
import net.minecraft.util.FormattedCharSequence;
//#if <=1.21.1
import org.joml.Matrix4f;
//#endif

/** A tooltip line with a player's head (and hat) before the name: 8x8 at the line's left, the name 10 to the right. */
//#if <=1.21.1
public record FaceLine(FormattedCharSequence name, ResourceLocation skin) implements ClientTooltipComponent {
//#else
public record FaceLine(FormattedCharSequence name, Identifier skin) implements ClientTooltipComponent {
//#endif

    private static final int FACE_SIZE = 8;
    private static final int FACE_ADVANCE = 10;

    @Override
    //#if <=1.21.1
    public int getHeight() {
    //#else
    public int getHeight(Font font) {
    //#endif
        return 10;
    }

    @Override
    public int getWidth(Font font) {
        return font.width(name) + FACE_ADVANCE;
    }

    @Override
    //#if <=1.21.1
    public void renderText(Font font, int x, int y, Matrix4f pose, MultiBufferSource.BufferSource buffers) {
        font.drawInBatch(name, x + FACE_ADVANCE, y, -1, true, pose, buffers, Font.DisplayMode.NORMAL, 0, 15728880);
    }
    //#else
    public void extractText(GuiGraphicsExtractor graphics, Font font, int x, int y) {
        graphics.text(font, name, x + FACE_ADVANCE, y, -1, true);
    }
    //#endif

    @Override
    //#if <=1.21.1
    public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
        PlayerFaceRenderer.draw(graphics, skin, x, y, FACE_SIZE);
    }
    //#else
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
        PlayerFaceExtractor.extractRenderState(graphics, skin, x, y, FACE_SIZE, true, false, -1);
    }
    //#endif
}
