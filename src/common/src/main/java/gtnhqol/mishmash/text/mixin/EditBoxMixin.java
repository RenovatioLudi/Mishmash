package gtnhqol.mishmash.text.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import gtnhqol.mishmash.text.StyledText;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * A text box draws what was typed, codes and all, so it has to measure it the same way or the cursor and the selection
 * end up in the wrong places.
 */
@Mixin(EditBox.class)
public abstract class EditBoxMixin {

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
        return StyledText.asTyped(() -> original.call(font, text));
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
        return StyledText.asTyped(() -> original.call(font, text, width));
    }

    //#if 1.20.1
    @WrapOperation(method = "setHighlightPos",
    //#else
    @WrapOperation(method = "scrollTo",
    //#endif
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;plainSubstrByWidth("
                    + "Ljava/lang/String;IZ)Ljava/lang/String;"))
    private String mishmash$tail(Font font, String text, int width, boolean tail, Operation<String> original) {
        return StyledText.asTyped(() -> original.call(font, text, width, tail));
    }
}
