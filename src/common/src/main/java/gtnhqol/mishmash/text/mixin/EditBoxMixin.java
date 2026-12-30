package gtnhqol.mishmash.text.mixin;

//#if >=26.1.2
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
//#endif
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//#if <=1.21.1
import java.util.function.BiFunction;
//#endif
import gtnhqol.mishmash.text.BoxText;
import gtnhqol.mishmash.text.StyledText;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A text box shows what typed codes will look like, as every 1.7.10 text field does with Angelica. */
@Mixin(EditBox.class)
public abstract class EditBoxMixin {

    @Shadow
    private String value;
    @Shadow
    private int displayPos;
    @Shadow
    @Final
    private Font font;
    @Shadow
    public abstract int getInnerWidth();
    @Unique
    private boolean mishmash$masked;

    //#if <=1.21.1
    @WrapOperation(method = "renderWidget", at = @At(value = "INVOKE",
            target = "Ljava/util/function/BiFunction;apply(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object mishmash$preview(BiFunction<?, ?, ?> formatter, Object text, Object from,
            Operation<Object> original) {
        return mishmash$applied((String) text, (Integer) from,
                (FormattedCharSequence) original.call(formatter, text, from));
    }
    //#else
    @ModifyReturnValue(method = "applyFormat", at = @At("RETURN"))
    private FormattedCharSequence mishmash$preview(FormattedCharSequence shown, String text, int from) {
        return mishmash$applied(text, from, shown);
    }
    //#endif

    /**
     * The game scrolls on by as many chars as do not fit, but a code that scrolls out frees no room: go on until the
     * position shows.
     */
    //#if 1.20.1
    @Inject(method = "setHighlightPos", at = @At("RETURN"))
    //#else
    @Inject(method = "scrollTo", at = @At("RETURN"))
    //#endif
    private void mishmash$keepShown(int position, CallbackInfo ci) {
        if (mishmash$masked || !StyledText.hasCodes(value)) return;
        int target = Math.max(0, Math.min(position, value.length()));
        if (target <= displayPos) return;
        int shown = BoxText.head(font, value, displayPos, value.substring(displayPos), getInnerWidth()).length();
        if (target > displayPos + shown) {
            displayPos = target - BoxText.tail(font, value, 0, value.substring(0, target), getInnerWidth()).length();
        }
    }

    /** Where {@code text} starts in the value, if it has to be measured by what its codes show; else -1. */
    @Unique
    private int mishmash$parsedFrom(String text) {
        if (mishmash$masked || !StyledText.hasCodes(value)) return -1;
        return BoxText.start(value, displayPos, text);
    }

    @Unique
    private FormattedCharSequence mishmash$applied(String part, int from, FormattedCharSequence shown) {
        FormattedCharSequence applied = StyledText.preview(value, from, part, shown);
        // a box that does not draw what was typed is measured by the game, as before
        mishmash$masked = applied == shown && StyledText.hasCodes(value);
        return applied;
    }

    //#if 1.20.1
    @WrapOperation(method = {"renderWidget", "onClick", "setHighlightPos", "getScreenX"},
    //#elif 1.21.1
    @WrapOperation(method = {"renderWidget", "onClick", "scrollTo", "getScreenX"},
    //#elif <=26.3
    @WrapOperation(method = {"extractWidgetRenderState", "findClickedPositionInText", "scrollTo",
            "updateTextPosition", "getScreenX"},
    //#else
    @WrapOperation(method = {"extractWidgetRenderState", "findClickedPositionInText", "scrollTo",
            "updateTextPosition", "getScreenX", "canChangeValueTo"},
    //#endif
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;width(Ljava/lang/String;)I"))
    private int mishmash$width(Font font, String text, Operation<Integer> original) {
        int from = mishmash$parsedFrom(text);
        return from < 0 ? original.call(font, text) : BoxText.width(font, value, from, text);
    }

    //#if 1.20.1
    @WrapOperation(method = {"renderWidget", "onClick", "setHighlightPos"},
    //#elif 1.21.1
    @WrapOperation(method = {"renderWidget", "onClick", "scrollTo"},
    //#else
    @WrapOperation(method = {"extractWidgetRenderState", "findClickedPositionInText", "scrollTo",
            "updateTextPosition"},
    //#endif
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;plainSubstrByWidth("
                    + "Ljava/lang/String;I)Ljava/lang/String;"))
    private String mishmash$head(Font font, String text, int width, Operation<String> original) {
        int from = mishmash$parsedFrom(text);
        return from < 0 ? original.call(font, text, width) : BoxText.head(font, value, from, text, width);
    }

    //#if 1.20.1
    @WrapOperation(method = "setHighlightPos",
    //#else
    @WrapOperation(method = "scrollTo",
    //#endif
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;plainSubstrByWidth("
                    + "Ljava/lang/String;IZ)Ljava/lang/String;"))
    private String mishmash$tail(Font font, String text, int width, boolean tail, Operation<String> original) {
        int from = mishmash$parsedFrom(text);
        if (from < 0) return original.call(font, text, width, tail);
        return tail ? BoxText.tail(font, value, from, text, width) : BoxText.head(font, value, from, text, width);
    }
}
