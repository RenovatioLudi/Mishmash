package gtnhqol.mishmash.mixin;

import com.mojang.blaze3d.platform.Window;
import gtnhqol.mishmash.client.CloseRequest;
import gtnhqol.mishmash.client.ConfirmExit;
//#if <=26.2
import org.lwjgl.glfw.GLFW;
//#endif
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 26.x starts a timer when the window is asked to close, which writes a crash report if the game is still running 15
 * seconds later. It is not started while the question is going to be asked.
 */
@Mixin(Window.class)
public abstract class WindowMixin implements CloseRequest {

    //#if <=26.2
    @Shadow @Final private long handle;
    //#else
    @Shadow private boolean shouldClose;
    //#endif

    @ModifyVariable(method = "setWindowCloseCallback", at = @At("HEAD"), argsOnly = true)
    private Runnable mishmash$holdCloseTimer(Runnable task) {
        return () -> {
            if (ConfirmExit.wanted()) ConfirmExit.holdCloseTimer(task);
            else task.run();
        };
    }

    @Override
    public void mishmash$clearCloseRequest() {
        //#if <=26.2
        GLFW.glfwSetWindowShouldClose(handle, false);
        //#else
        shouldClose = false;
        //#endif
    }
}
