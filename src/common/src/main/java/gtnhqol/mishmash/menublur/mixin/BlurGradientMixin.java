package gtnhqol.mishmash.menublur.mixin;

import gtnhqol.mishmash.menublur.MenuBlur;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Swaps the game's dark gradient behind menus for the lighter one while blurring. */
@Mixin(Screen.class)
public abstract class BlurGradientMixin {

    @ModifyArg(method = "renderBackground", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;fillGradient(IIIIII)V"), index = 4)
    private int mishmash$top(int color) {
        return MenuBlur.topColor(color);
    }

    @ModifyArg(method = "renderBackground", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;fillGradient(IIIIII)V"), index = 5)
    private int mishmash$bottom(int color) {
        return MenuBlur.bottomColor(color);
    }
}
