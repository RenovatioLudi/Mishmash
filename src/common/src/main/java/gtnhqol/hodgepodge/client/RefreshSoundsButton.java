package gtnhqol.hodgepodge.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** "Refresh Sounds" as a row of the options list, 200 wide and centred. */
//#if 1.21.1
public final class RefreshSoundsButton extends Button {
//#else
public final class RefreshSoundsButton extends Button.Plain {
//#endif

    public RefreshSoundsButton() {
        super(0, 0, 200, 20, Component.translatable("hodgepodge.soundsmenu.refreshsounds"),
                button -> Minecraft.getInstance().getSoundManager().reload(), DEFAULT_NARRATION);
    }

    /** The list puts a single widget at the left of its 310 wide row. */
    @Override
    public void setX(int x) {
        super.setX(x + 55);
    }
}
