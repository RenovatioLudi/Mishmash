package gtnhqol.mishmash.text.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import gtnhqol.mishmash.text.StyledText;
//#if <=1.21.1
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
//#else
import net.minecraft.client.gui.font.glyphs.BakedSheetGlyph;
//#endif
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Draws a glyph upside down by swapping the top and bottom of its texture. */
//#if <=1.21.1
@Mixin(BakedGlyph.class)
//#else
@Mixin(BakedSheetGlyph.class)
//#endif
public abstract class GlyphFlipMixin {

    @Shadow @Final private float v0;
    @Shadow @Final private float v1;

    //#if <=1.21.1
    @ModifyExpressionValue(method = "render", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;v0:F"))
    //#else
    @ModifyExpressionValue(method = "render", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/gui/font/glyphs/BakedSheetGlyph;v0:F"))
    //#endif
    private float mishmash$top(float value) {
        return StyledText.flipGlyph ? v1 : value;
    }

    //#if <=1.21.1
    @ModifyExpressionValue(method = "render", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;v1:F"))
    //#else
    @ModifyExpressionValue(method = "render", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/gui/font/glyphs/BakedSheetGlyph;v1:F"))
    //#endif
    private float mishmash$bottom(float value) {
        return StyledText.flipGlyph ? v0 : value;
    }
}
