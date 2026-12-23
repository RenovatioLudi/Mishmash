package gtnhqol.mishmash.f3.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import gtnhqol.mishmash.f3.Canvas;
import gtnhqol.mishmash.f3.Capture;
import gtnhqol.mishmash.f3.F3;
import gtnhqol.mishmash.f3.Sheet;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 26.1 to 26.3: draws panels in place of the two columns of lines. */
@Mixin(DebugScreenOverlay.class)
public abstract class ColumnsMixin {

    @Unique private final Capture mishmash$capture = new Capture();
    @Unique private final Sheet mishmash$sheet = new Sheet();
    @Unique private List<String> mishmash$left = List.of();

    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void mishmash$start(CallbackInfo ci) {
        mishmash$capture.clear();
    }

    @WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/debug/DebugScreenEntry;display("
                    + "Lnet/minecraft/client/gui/components/debug/DebugScreenDisplayer;"
                    + "Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/chunk/LevelChunk;"
                    + "Lnet/minecraft/world/level/chunk/LevelChunk;)V"))
    private void mishmash$watch(DebugScreenEntry entry, DebugScreenDisplayer displayer, Level level,
            LevelChunk client, LevelChunk server, Operation<Void> original, @Local Identifier id) {
        original.call(entry, F3.panelsOn() ? mishmash$capture.watch(displayer, id) : displayer, level, client, server);
    }

    @Inject(method = "extractLines", at = @At("HEAD"), cancellable = true)
    private void mishmash$panels(GuiGraphicsExtractor graphics, List<String> lines, boolean alignLeft,
            //#if >=26.3
            int screenWidth,
            //#endif
            CallbackInfo ci) {
        if (!F3.panelsOn()) return;
        if (alignLeft) {
            mishmash$left = lines;
            ci.cancel();
            return;
        }
        try {
            DebugScreenOverlay self = (DebugScreenOverlay) (Object) this;
            Minecraft mc = Minecraft.getInstance();
            mishmash$capture.fill(mishmash$sheet, mishmash$left, lines);
            // leave the bottom to the charts where they are drawn
            boolean fps = self.showFpsCharts();
            boolean network = self.showNetworkCharts();
            int leftReserve = fps || network && !mc.isLocalServer() ? 69 : 0;
            int rightReserve = fps && mc.hasSingleplayerServer() || network ? 69 : 0;
            boolean alwaysOnly = !mc.debugEntries.isOverlayVisible();
            //#if >=26.3
            // the game has its own F3 text size here and has applied it, so the screen is this large
            int screenHeight = Math.round(graphics.guiHeight() * (screenWidth / (float) graphics.guiWidth()));
            mishmash$sheet.drawScaled(new Canvas(graphics), screenWidth, screenHeight, leftReserve, rightReserve,
                    alwaysOnly);
            //#else
            mishmash$sheet.draw(new Canvas(graphics), leftReserve, rightReserve, alwaysOnly);
            //#endif
            ci.cancel();
        } catch (Exception e) {
            F3.disable(e);
        }
    }
}
