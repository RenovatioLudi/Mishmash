package gtnhqol.mishmash.tabfaces.mixin;

import gtnhqol.mishmash.tabfaces.client.ServerListFaces;
import java.util.List;
//#if <=1.21.1
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Every tooltip passes here on its way to the screen, whichever loader or screen method made it. */
//#if <=1.21.1
@Mixin(GuiGraphics.class)
//#else
@Mixin(GuiGraphicsExtractor.class)
//#endif
public abstract class TooltipMixin {

    //#if <=1.21.1
    @ModifyVariable(method = "renderTooltipInternal", at = @At("HEAD"), argsOnly = true)
    //#else
    @ModifyVariable(method = "setTooltipForNextFrameInternal", at = @At("HEAD"), argsOnly = true)
    //#endif
    private List<ClientTooltipComponent> mishmash$facesaddFaces(List<ClientTooltipComponent> lines) {
        return ServerListFaces.addFaces(lines);
    }
}
