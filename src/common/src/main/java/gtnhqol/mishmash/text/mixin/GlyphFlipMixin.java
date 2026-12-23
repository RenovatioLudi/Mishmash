package gtnhqol.mishmash.text.mixin;

import gtnhqol.mishmash.text.FlippableGlyph;
//#if <=1.21.1
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
//#else
import net.minecraft.client.gui.font.glyphs.BakedSheetGlyph;
//#endif
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Lets a glyph be turned over around one draw call. Sodium, Embeddium, Rubidium and Iris replace the body of the draw
 * method, so changing what that method reads would not reach them; all of them read these two fields.
 */
//#if <=1.21.1
@Mixin(BakedGlyph.class)
//#else
@Mixin(BakedSheetGlyph.class)
//#endif
public abstract class GlyphFlipMixin implements FlippableGlyph {

    @Shadow @Final @Mutable private float v0;
    @Shadow @Final @Mutable private float v1;

    @Override
    public void mishmash$flip() {
        float top = v0;
        v0 = v1;
        v1 = top;
    }
}
