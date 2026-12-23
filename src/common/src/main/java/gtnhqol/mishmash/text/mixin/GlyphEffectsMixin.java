package gtnhqol.mishmash.text.mixin;

//#if <=1.21.1
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.vertex.VertexConsumer;
import gtnhqol.mishmash.text.FlippableGlyph;
import gtnhqol.mishmash.text.StyleFx;
import gtnhqol.mishmash.text.StyledText;
import gtnhqol.mishmash.text.TextFx;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.network.chat.Style;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Wave, upside-down and shadow codes, glyph by glyph. */
@Mixin(targets = "net.minecraft.client.gui.Font$StringRenderOutput")
public abstract class GlyphEffectsMixin {

    @Shadow @Final private boolean dropShadow;

    @WrapOperation(method = "accept", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Font;renderChar(Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;ZZF"
                    + "FFLorg/joml/Matrix4f;Lcom/mojang/blaze3d/vertex/VertexConsumer;FFFFI)V"))
    private void mishmash$effects(Font font, BakedGlyph glyph, boolean bold, boolean italic, float boldOffset, float x,
            float y, Matrix4f pose, VertexConsumer buffer, float red, float green, float blue, float alpha, int light,
            Operation<Void> original, @Local(argsOnly = true) Style style, @Local GlyphInfo info) {
        TextFx fx = StyleFx.of(style);
        if (fx == null) {
            original.call(font, glyph, bold, italic, boldOffset, x, y, pose, buffer, red, green, blue, alpha, light);
            return;
        }
        float lift = fx.wave() ? fx.waveOffset(StyledText.waveAmplitude()) : 0F;
        FlippableGlyph flipped = fx.upsideDown() && (Object) glyph instanceof FlippableGlyph turns ? turns : null;
        if (flipped != null) flipped.mishmash$flip();
        try {
            if (fx.shadow()) {
                boolean custom = fx.shadowRgb() >= 0;
                float shadowRed = custom ? (fx.shadowRgb() >> 16 & 0xFF) / 255F : red * 0.25F;
                float shadowGreen = custom ? (fx.shadowRgb() >> 8 & 0xFF) / 255F : green * 0.25F;
                float shadowBlue = custom ? (fx.shadowRgb() & 0xFF) / 255F : blue * 0.25F;
                if (dropShadow) {
                    // the game is drawing its shadow pass: only the colour can differ
                    if (custom) {
                        red = shadowRed;
                        green = shadowGreen;
                        blue = shadowBlue;
                    }
                } else {
                    float offset = info.getShadowOffset();
                    original.call(font, glyph, bold, italic, boldOffset, x + offset, y + offset + lift, pose, buffer,
                            shadowRed, shadowGreen, shadowBlue, alpha, light);
                }
            }
            original.call(font, glyph, bold, italic, boldOffset, x, y + lift, pose, buffer, red, green, blue, alpha,
                    light);
        } finally {
            if (flipped != null) flipped.mishmash$flip();
        }
    }
}
//#else
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import gtnhqol.mishmash.text.StyleFx;
import gtnhqol.mishmash.text.StyledText;
import gtnhqol.mishmash.text.TextFx;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.network.chat.Style;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Wave and shadow codes, glyph by glyph. */
@Mixin(targets = "net.minecraft.client.gui.Font$PreparedTextBuilder")
public abstract class GlyphEffectsMixin {

    @WrapOperation(method = "accept(ILnet/minecraft/network/chat/Style;Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;createGlyph(FFII"
                    + "Lnet/minecraft/network/chat/Style;FF)Lnet/minecraft/client/gui/font/TextRenderable$Styled;"))
    private TextRenderable.Styled mishmash$wave(BakedGlyph glyph, float x, float y, int color, int shadowColor,
            Style style, float boldOffset, float shadowOffset, Operation<TextRenderable.Styled> original) {
        TextFx fx = StyleFx.of(style);
        if (fx != null && fx.wave()) y += fx.waveOffset(StyledText.waveAmplitude());
        return original.call(glyph, x, y, color, shadowColor, style, boldOffset, shadowOffset);
    }

    @ModifyReturnValue(method = "getShadowColor", at = @At("RETURN"))
    private int mishmash$shadow(int shadow, @Local(argsOnly = true) Style style,
            @Local(argsOnly = true) int textColor) {
        TextFx fx = StyleFx.of(style);
        if (fx == null || !fx.shadow()) return shadow;
        int rgb = fx.shadowRgb() >= 0 ? fx.shadowRgb() : ARGB.scaleRGB(textColor, 0.25F);
        return ARGB.color(ARGB.alpha(textColor), rgb);
    }
}
//#endif
