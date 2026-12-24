package gtnhqol.mishmash.effects.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import gtnhqol.mishmash.effects.client.StatusList;
//#if <=1.21.1
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
//#if 1.21.1 26.1.2 26.2 26.3
import net.minecraft.client.DeltaTracker;
//#endif
//#if <=26.1.2
import net.minecraft.client.gui.Gui;
//#else
import net.minecraft.client.gui.Hud;
//#endif
import org.spongepowered.asm.mixin.Mixin;

/**
 * Vanilla's effect icons in the top right corner, which the list replaces. 1.7.10 had none. The whole method is skipped,
 * with what other mods have put into it: cancelling at its start ran FTB Chunks' pose push but not its pop, which moved
 * everything drawn afterwards, and running it with no effects made Xaero's Minimap move down for icons that are not there.
 * This is what hides them on Fabric; Forge and NeoForge skip the whole layer before the method is reached.
 */
//#if <=26.1.2
@Mixin(Gui.class)
//#else
@Mixin(Hud.class)
//#endif
public class CornerIconsMixin {

    //#if 1.20.1
    @WrapMethod(method = "renderEffects")
    private void mishmash$hideForList(GuiGraphics graphics, Operation<Void> original) {
        if (!StatusList.hidesVanillaIcons()) original.call(graphics);
    }
    //#elif 1.21.1
    @WrapMethod(method = "renderEffects")
    private void mishmash$hideForList(GuiGraphics graphics, DeltaTracker delta, Operation<Void> original) {
        if (!StatusList.hidesVanillaIcons()) original.call(graphics, delta);
    }
    //#elif <=26.3
    @WrapMethod(method = "extractEffects")
    private void mishmash$hideForList(GuiGraphicsExtractor graphics, DeltaTracker delta, Operation<Void> original) {
        if (!StatusList.hidesVanillaIcons()) original.call(graphics, delta);
    }
    //#else
    @WrapMethod(method = "extractEffects")
    private void mishmash$hideForList(GuiGraphicsExtractor graphics, Operation<Void> original) {
        if (!StatusList.hidesVanillaIcons()) original.call(graphics);
    }
    //#endif
}
