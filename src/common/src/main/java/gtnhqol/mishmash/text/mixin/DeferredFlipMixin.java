package gtnhqol.mishmash.text.mixin;

import gtnhqol.mishmash.text.StyleFx;
import gtnhqol.mishmash.text.StyledText;
import gtnhqol.mishmash.text.TextFx;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** From 26.1 glyphs are drawn later than they are read, so each one says for itself whether it is upside down. */
@Mixin(targets = "net.minecraft.client.gui.font.glyphs.BakedSheetGlyph$GlyphInstance")
public abstract class DeferredFlipMixin {

    @Shadow public abstract Style style();

    @Inject(method = "render", at = @At("HEAD"))
    private void mishmash$flip(CallbackInfo ci) {
        TextFx fx = StyleFx.of(style());
        StyledText.flipGlyph = fx != null && fx.upsideDown();
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void mishmash$unflip(CallbackInfo ci) {
        StyledText.flipGlyph = false;
    }
}
