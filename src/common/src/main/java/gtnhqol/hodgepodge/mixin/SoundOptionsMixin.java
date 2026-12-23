package gtnhqol.hodgepodge.mixin;

import gtnhqol.hodgepodge.Hodgepodge;
//#if 1.20.1
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.OptionsSubScreen;
import net.minecraft.client.gui.screens.SoundOptionsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.injection.ModifyArg;
//#else
import gtnhqol.hodgepodge.client.RefreshSoundsButton;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.options.SoundOptionsScreen;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The "Refresh Sounds" button under Music &amp; Sounds. */
@Mixin(SoundOptionsScreen.class)
public abstract class SoundOptionsMixin extends OptionsSubScreen {

    private SoundOptionsMixin() {
        super(null, null, null);
    }

    //#if 1.20.1
    // the list only holds options here, so it ends 24 higher and the button goes between it and Done
    @ModifyArg(method = "init", index = 4, require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/OptionsList;<init>(Lnet/minecraft/client/Minecraft;IIIII)V"))
    private int hodgepodge$shorterList(int bottom) {
        return Hodgepodge.settings.reloadSoundsButton ? bottom - 24 : bottom;
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void hodgepodge$addButton(CallbackInfo ci) {
        if (!Hodgepodge.settings.reloadSoundsButton) return;
        this.addRenderableWidget(Button.builder(Component.translatable("hodgepodge.soundsmenu.refreshsounds"),
                button -> Minecraft.getInstance().getSoundManager().reload())
                .bounds(this.width / 2 - 100, this.height - 52, 200, 20).build());
    }
    //#else
    @Inject(method = "addOptions", at = @At("TAIL"))
    private void hodgepodge$addButton(CallbackInfo ci) {
        if (Hodgepodge.settings.reloadSoundsButton && this.list != null) {
            this.list.addSmall(new RefreshSoundsButton(), null);
        }
    }
    //#endif
}
