package gtnhqol.mishmash.text.mixin;

import gtnhqol.mishmash.text.StyledText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.util.StringDecomposer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(StringDecomposer.class)
public abstract class StringDecomposerMixin {

    @Inject(method = "iterateFormatted(Ljava/lang/String;ILnet/minecraft/network/chat/Style;"
            + "Lnet/minecraft/network/chat/Style;Lnet/minecraft/util/FormattedCharSink;)Z", at = @At("HEAD"),
            cancellable = true)
    private static void mishmash$styledText(String text, int start, Style current, Style reset, FormattedCharSink sink,
            CallbackInfoReturnable<Boolean> cir) {
        Boolean result = StyledText.iterate(text, start, current, reset, sink);
        if (result != null) cir.setReturnValue(result);
    }
}
