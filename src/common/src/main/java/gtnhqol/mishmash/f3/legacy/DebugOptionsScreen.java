package gtnhqol.mishmash.f3.legacy;

import com.mojang.blaze3d.platform.InputConstants;
import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.f3.api.DebugScreenApi;
import gtnhqol.mishmash.f3.mixin.KeyboardHandlerAccessor;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

/** F3 + F6: each entry off, only with F3, or always. Laid out as 26.x's screen. */
public final class DebugOptionsScreen extends Screen {

    private static final int HEADER = 61;
    private static final int FOOTER = 33;
    private static final int ROW_WIDTH = 350;
    private static final int ROW_HEIGHT = 20;
    private static final int BUTTON_WIDTH = 60;
    private static final int BUTTON_GAP = 2;
    private static final int CHOICES_WIDTH = BUTTON_WIDTH * 3 + BUTTON_GAP * 2;
    private static final int ARROW_WIDTH = 20;
    private static final int FOOTER_BUTTON = 120;
    private static final String TEXT_SIZE = "f3_text_size";
    private static final int WARNING = -2142128;
    private static final int UNSELECTED = -4539718;

    /** A category heading (no buttons) or an entry with its buttons. */
    private record Row(Component label, String id, List<Button> buttons) {
    }

    private final List<Row> rows = new ArrayList<>();
    private final List<Button> profileButtons = new ArrayList<>();
    private EditBox search;
    private double scroll;
    private int titleX;
    private int titleY;

    public DebugOptionsScreen() {
        super(Component.translatable("mishmash.f3.options.title"));
    }

    @Override
    protected void init() {
        int third = ROW_WIDTH / 3;
        int titleWidth = font.width(title);
        int rowX = (width - (third + 8 + titleWidth + 8 + third)) / 2;
        titleX = rowX + third + 8;
        titleY = 7;
        String typed = search == null ? "" : search.getValue();
        Component hint = Component.translatable("mishmash.f3.options.search");
        search = new EditBox(font, titleX + titleWidth + 8, titleY, third, ROW_HEIGHT, hint);
        search.setHint(hint);
        search.setValue(typed);
        search.setResponder(text -> rebuild());
        addRenderableWidget(search);
        setInitialFocus(search);

        profileButtons.clear();
        int x = (width - (FOOTER_BUTTON * 3 + 4 * 2)) / 2;
        int y = height - 26;
        for (EntryList.Profile profile : EntryList.Profile.values()) {
            Button button = Button.builder(
                    Component.translatable("mishmash.f3.options.profile." + profile.name().toLowerCase(Locale.ROOT)),
                    pressed -> {
                        LegacyF3.entries().load(profile);
                        refresh();
                    }).bounds(x, y, FOOTER_BUTTON, 20).build();
            profileButtons.add(addRenderableWidget(button));
            x += FOOTER_BUTTON + 4;
        }
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, pressed -> onClose())
                .bounds(x, y, FOOTER_BUTTON, 20).build());
        rebuild();
    }

    private void rebuild() {
        rows.clear();
        String wanted = search.getValue().toLowerCase(Locale.ROOT);
        List<String> text = new ArrayList<>();
        List<String> overlays = new ArrayList<>();
        for (EntryId id : EntryId.values()) {
            (id.panel != null ? text : overlays).add(id.id);
        }
        for (DebugScreenApi.Registered mod : DebugScreenApi.entries()) text.add(mod.id());
        category("mishmash.f3.options.category.text", text, wanted);
        category("mishmash.f3.options.category.renderer", overlays, wanted);
        if (TEXT_SIZE.contains(wanted)) {
            rows.add(new Row(Component.translatable("mishmash.f3.options.category.layout"), null, List.of()));
            List<Button> arrows = List.of(arrow("<", -1), arrow(">", 1));
            rows.add(new Row(Component.translatable("mishmash.f3.options.text_size"), TEXT_SIZE, arrows));
        }
        refresh();
        scroll = Mth.clamp(scroll, 0, maxScroll());
    }

    private Button arrow(String text, int step) {
        return Button.builder(Component.literal(text), pressed -> {
            int most = (int) minecraft.getWindow().getGuiScale();
            // from "match the game" through "auto" to the GUI scale in use, and round again
            int next = Mth.clamp(Mishmash.settings.f3Scale, -1, most) + step;
            Mishmash.settings.setF3Scale(next > most ? -1 : next < -1 ? most : next);
        }).bounds(0, 0, ARROW_WIDTH, 16).build();
    }

    private static Component sizeName() {
        int scale = Mishmash.settings.f3Scale;
        if (scale < 0) return Component.translatable("mishmash.f3.options.text_size.match");
        if (scale == 0) return Component.translatable("mishmash.f3.options.text_size.auto");
        return Component.literal(Integer.toString(scale));
    }

    private void category(String key, List<String> ids, String wanted) {
        boolean headed = false;
        for (String id : ids) {
            if (!id.contains(wanted)) continue;
            if (!headed) {
                rows.add(new Row(Component.translatable(key), null, List.of()));
                headed = true;
            }
            List<Button> buttons = new ArrayList<>();
            for (EntryList.Status status : choices(id)) {
                buttons.add(Button.builder(Component.empty(), pressed -> {
                    LegacyF3.entries().set(id, status);
                    refresh();
                }).bounds(0, 0, BUTTON_WIDTH, 16).build());
            }
            rows.add(new Row(Component.literal(id), id, buttons));
        }
    }

    private static List<EntryList.Status> choices(String id) {
        for (EntryId entry : EntryId.values()) {
            if (entry.id.equals(id) && !entry.supportsAlways()) {
                return List.of(EntryList.Status.NEVER, EntryList.Status.IN_OVERLAY);
            }
        }
        return List.of(EntryList.Status.values());
    }

    private void refresh() {
        EntryList list = LegacyF3.entries();
        for (int i = 0; i < profileButtons.size(); i++) {
            profileButtons.get(i).active = list.profile() != EntryList.Profile.values()[i];
        }
        for (Row row : rows) {
            if (row.id() == null || TEXT_SIZE.equals(row.id())) continue;
            EntryList.Status current = list.status(row.id());
            for (EntryList.Status status : choices(row.id())) {
                Button button = row.buttons().get(status.ordinal());
                boolean chosen = status == current;
                int colour = !chosen ? UNSELECTED : switch (status) {
                    case NEVER -> -1;
                    case IN_OVERLAY -> -171;
                    case ALWAYS_ON -> WARNING;
                };
                Component name = switch (status) {
                    case NEVER -> CommonComponents.OPTION_OFF;
                    case IN_OVERLAY -> Component.translatable("mishmash.f3.options.in_overlay");
                    case ALWAYS_ON -> Component.translatable("mishmash.f3.options.always");
                };
                button.setMessage(name.copy().withStyle(style -> style.withColor(colour & 0xFFFFFF)));
                button.active = !chosen;
            }
        }
    }

    private int maxScroll() {
        return Math.max(0, rows.size() * ROW_HEIGHT + 4 - (height - HEADER - FOOTER));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        //#if 1.20.1
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        //#else
        super.render(graphics, mouseX, mouseY, partialTick);
        //#endif
        graphics.drawString(font, title, titleX, titleY + 6, -1);
        int y = titleY + ROW_HEIGHT + 8;
        for (FormattedCharSequence line : font.split(Component.translatable("mishmash.f3.options.warning"), ROW_WIDTH)) {
            graphics.drawString(font, line, (width - font.width(line)) / 2, y, WARNING);
            y += 9;
        }

        int bottom = height - FOOTER;
        graphics.fill(0, HEADER, width, bottom, 0x70000000);
        graphics.enableScissor(0, HEADER, width, bottom);
        int left = width / 2 - ROW_WIDTH / 2;
        boolean inList = mouseY >= HEADER && mouseY < bottom;
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            int top = HEADER + 4 + i * ROW_HEIGHT - (int) scroll;
            boolean visible = top + ROW_HEIGHT > HEADER && top < bottom;
            int choicesLeft = left + ROW_WIDTH - 2 - CHOICES_WIDTH;
            boolean textSize = TEXT_SIZE.equals(row.id());
            for (int b = 0; b < row.buttons().size(); b++) {
                Button button = row.buttons().get(b);
                // an entry without "Always" leaves that column empty; the arrows sit at both ends
                button.setX(textSize ? choicesLeft + b * (CHOICES_WIDTH - ARROW_WIDTH)
                        : choicesLeft + b * (BUTTON_WIDTH + BUTTON_GAP));
                button.setY(top + 2);
                button.visible = visible;
                if (visible) button.render(graphics, mouseX, inList ? mouseY : -1, partialTick);
            }
            if (!visible) continue;
            if (row.id() == null) {
                graphics.drawCenteredString(font, row.label(), width / 2, top + 7, -1);
            } else {
                graphics.drawString(font, row.label(), left + 2, top + 7, -1);
            }
            if (textSize) {
                graphics.drawCenteredString(font, sizeName(), choicesLeft + CHOICES_WIDTH / 2, top + 6, -1);
            }
        }
        graphics.disableScissor();
        if (maxScroll() > 0) {
            int length = bottom - HEADER;
            int thumb = Mth.clamp(length * length / (rows.size() * ROW_HEIGHT + 4), 32, length - 8);
            int x = left + ROW_WIDTH + 8;
            int top = HEADER + (int) (scroll * (length - thumb) / maxScroll());
            graphics.fill(x, HEADER, x + 6, bottom, 0xFF000000);
            graphics.fill(x, top, x + 6, top + thumb, 0xFF808080);
            graphics.fill(x, top, x + 5, top + thumb - 1, 0xFFC0C0C0);
        }
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        // 295 and 292 are GLFW's F6 and F3
        if (key == 295 && InputConstants.isKeyDown(minecraft.getWindow().getWindow(), 292)) {
            keepF3Release(true);
            onClose();
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(int key, int scanCode, int modifiers) {
        // after F3 + F6 the game waits for this release, which it does not see while a screen is open
        if (key == 292) keepF3Release(false);
        return super.keyReleased(key, scanCode, modifiers);
    }

    private void keepF3Release(boolean keep) {
        if ((Object) minecraft.keyboardHandler instanceof KeyboardHandlerAccessor keyboard) {
            keyboard.mishmash$setHandledDebugKey(keep);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (mouseY >= HEADER && mouseY < height - FOOTER) {
            for (Row row : rows) {
                for (Button choice : row.buttons()) {
                    if (choice.mouseClicked(mouseX, mouseY, button)) return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    //#if 1.20.1
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
    //#else
    public boolean mouseScrolled(double mouseX, double mouseY, double sideways, double amount) {
    //#endif
        scroll = Mth.clamp(scroll - amount * ROW_HEIGHT / 2, 0, maxScroll());
        return true;
    }
}
