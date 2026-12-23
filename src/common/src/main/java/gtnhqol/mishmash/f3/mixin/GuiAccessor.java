package gtnhqol.mishmash.f3.mixin;

//#if 1.20.1
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Gui.class)
public interface GuiAccessor {

    @Accessor("debugScreen")
    DebugScreenOverlay mishmash$debugOverlay();
}
//#endif
