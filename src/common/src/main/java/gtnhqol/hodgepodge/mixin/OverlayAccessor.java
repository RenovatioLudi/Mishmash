package gtnhqol.hodgepodge.mixin;

//#if <=26.1.2
import net.minecraft.client.gui.Gui;
//#else
import net.minecraft.client.gui.Hud;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

//#if <=26.1.2
@Mixin(Gui.class)
//#else
@Mixin(Hud.class)
//#endif
public interface OverlayAccessor {

    @Accessor("overlayMessageTime")
    void hodgepodge$setOverlayMessageTime(int ticks);
}
