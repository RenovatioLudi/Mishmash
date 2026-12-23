package gtnhqol.mishmash.client;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
//#if >=26.1.2
import net.minecraft.client.gui.layouts.LinearLayout;
//#endif
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
//#if >=26.1.2
import net.minecraft.client.input.KeyEvent;
//#endif
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * "Yes", "No" and "Don't Show Again!", which quits and stops asking. As in GT New Horizons, Enter means yes and Escape
 * means no.
 */
public final class ConfirmExitScreen extends ConfirmScreen {

    private static final int SHORT = 70;
    private static final int LONG = 140;

    ConfirmExitScreen(Screen previous) {
        this(previous, typed(previous));
    }

    private ConfirmExitScreen(Screen previous, String typedInChat) {
        super(yes -> {
            if (yes) ConfirmExit.quit(false);
            else ConfirmExit.stay(previous, typedInChat);
        }, Component.translatable("mishmash.confirmExit.title"), CommonComponents.EMPTY);
    }

    /** What is in the chat box, read before the box is closed: reopening it starts it afresh. */
    private static String typed(Screen previous) {
        EditBox input = ConfirmExit.chatInput(previous);
        return input == null ? null : input.getValue();
    }

    //#if <=1.21.1
    @Override
    protected void addButtons(int y) {
        int left = width / 2 - (SHORT + 5 + SHORT + 5 + LONG) / 2;
        addExitButton(Button.builder(yesButton, button -> callback.accept(true)).bounds(left, y, SHORT, 20).build());
        addExitButton(Button.builder(noButton, button -> callback.accept(false))
                .bounds(left + SHORT + 5, y, SHORT, 20).build());
        addExitButton(Button.builder(Component.translatable("mishmash.confirmExit.never"), button -> ConfirmExit.quit(true))
                .bounds(left + 2 * (SHORT + 5), y, LONG, 20).build());
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        // Enter or keypad Enter with no button chosen
        if (getFocused() == null && (key == 257 || key == 335)) {
            callback.accept(true);
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }
    //#else
    @Override
    protected void addButtons(LinearLayout buttons) {
        yesButton = buttons.addChild(Button.builder(yesButtonComponent, button -> callback.accept(true))
                .width(SHORT).build());
        noButton = buttons.addChild(Button.builder(noButtonComponent, button -> callback.accept(false))
                .width(SHORT).build());
        buttons.addChild(Button.builder(Component.translatable("mishmash.confirmExit.never"),
                button -> ConfirmExit.quit(true)).width(LONG).build());
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        // Enter with no button chosen
        if (getFocused() == null && event.isConfirmation()) {
            callback.accept(true);
            return true;
        }
        return super.keyPressed(event);
    }
    //#endif
}
