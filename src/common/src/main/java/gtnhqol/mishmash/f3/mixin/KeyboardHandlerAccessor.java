package gtnhqol.mishmash.f3.mixin;

import net.minecraft.client.KeyboardHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(KeyboardHandler.class)
public interface KeyboardHandlerAccessor {

    /** While set, the next release of F3 does not open or close the F3 screen. */
    @Accessor("handledDebugKey")
    void mishmash$setHandledDebugKey(boolean handled);
}
