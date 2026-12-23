package gtnhqol.mishmash.text.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import gtnhqol.mishmash.text.StyleFx;
import gtnhqol.mishmash.text.TextFx;
import java.util.Objects;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
//#if <=1.21.1
import net.minecraft.resources.ResourceLocation;
//#else
import net.minecraft.network.chat.FontDescription;
//#endif
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;

/** Lets a style carry {@link TextFx}, and keeps it on every style made from one that has it. */
@Mixin(Style.class)
public abstract class StyleMixin implements StyleFx {

    @Shadow @Final TextColor color;
    //#if >=26.1.2
    @Shadow @Final Integer shadowColor;
    //#endif
    @Shadow @Final Boolean bold;
    @Shadow @Final Boolean italic;
    @Shadow @Final Boolean underlined;
    @Shadow @Final Boolean strikethrough;
    @Shadow @Final Boolean obfuscated;
    @Shadow @Final ClickEvent clickEvent;
    @Shadow @Final HoverEvent hoverEvent;
    @Shadow @Final String insertion;
    //#if <=1.21.1
    @Shadow @Final ResourceLocation font;
    //#else
    @Shadow @Final FontDescription font;
    //#endif

    @Unique private TextFx mishmash$fx;

    //#if <=1.21.1
    @Invoker("<init>")
    static Style mishmash$create(TextColor color, Boolean bold, Boolean italic, Boolean underlined,
            Boolean strikethrough, Boolean obfuscated, ClickEvent clickEvent, HoverEvent hoverEvent, String insertion,
            ResourceLocation font) {
        throw new AssertionError();
    }
    //#else
    @Invoker("<init>")
    static Style mishmash$create(TextColor color, Integer shadowColor, Boolean bold, Boolean italic, Boolean underlined,
            Boolean strikethrough, Boolean obfuscated, ClickEvent clickEvent, HoverEvent hoverEvent, String insertion,
            FontDescription font) {
        throw new AssertionError();
    }
    //#endif

    @Override
    public TextFx mishmash$fx() {
        return mishmash$fx;
    }

    @Override
    public Style mishmash$withFx(TextFx fx) {
        //#if <=1.21.1
        Style copy = mishmash$create(color, bold, italic, underlined, strikethrough, obfuscated, clickEvent, hoverEvent,
                insertion, font);
        //#else
        Style copy = mishmash$create(color, shadowColor, bold, italic, underlined, strikethrough, obfuscated, clickEvent,
                hoverEvent, insertion, font);
        //#endif
        ((StyleMixin) (Object) copy).mishmash$fx = fx;
        return copy;
    }

    @ModifyReturnValue(method = {"withColor*", "withBold", "withItalic", "withUnderlined", "withStrikethrough",
            "withObfuscated", "withClickEvent", "withHoverEvent", "withInsertion", "withFont", "applyFormat",
            "applyLegacyFormat", "applyFormats"
            //#if >=26.1.2
            , "withShadowColor"
            //#endif
    }, at = @At("RETURN"))
    private Style mishmash$keepFx(Style result) {
        if (mishmash$fx != null && result != (Object) this && result != Style.EMPTY) {
            ((StyleMixin) (Object) result).mishmash$fx = mishmash$fx;
        }
        return result;
    }

    /**
     * The game joins neighbouring characters of equal style into one run, so styles that differ only in their effects
     * must not count as equal. {@code equals} is Java's own name, hence no remapping.
     */
    @ModifyReturnValue(method = "equals", at = @At("RETURN"), remap = false)
    private boolean mishmash$sameFx(boolean equal, @Local(argsOnly = true) Object other) {
        return equal && (other == (Object) this || Objects.equals(mishmash$fx, ((StyleMixin) other).mishmash$fx));
    }

    @ModifyReturnValue(method = "applyTo", at = @At("RETURN"))
    private Style mishmash$mergeFx(Style result, Style parent) {
        // "result" may be one of the two inputs, which must stay as they are
        if (result != (Object) this && result != parent && result != Style.EMPTY) {
            StyleMixin made = (StyleMixin) (Object) result;
            made.mishmash$fx = mishmash$fx != null ? mishmash$fx : ((StyleMixin) (Object) parent).mishmash$fx;
        }
        return result;
    }
}
