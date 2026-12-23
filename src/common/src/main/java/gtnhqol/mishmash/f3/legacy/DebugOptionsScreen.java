package gtnhqol.mishmash.f3.legacy;

import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.f3.api.DebugScreenApi;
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
        int x = (width - (120 + 8 + 120 + 8 + 60)) / 2;
        int y = height - FOOTER + (FOOTER - 20) / 2;
        for (EntryList.Profile profile : EntryList.Profile.values()) {
            Button button = Button.builder(
                    Component.translatable("mishmash.f3.options.profile." + profile.name().toLowerCase(Locale.ROOT)),
                    pressed -> {
                        LegacyF3.entries().load(profile);
                        refresh();
                    }).bounds(x, y, 120, 20).build();
            profileButtons.add(addRenderableWidget(button));
            x += 128;
        }
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, pressed -> onClose()).bounds(x, y, 60, 20).build());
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
        if ("f3_text_size".contains(wanted)) {
            rows.add(new Row(Component.translatable("mishmash.f3.options.category.layout"), null, List.of()));
            Button size = Button.builder(sizeName(), pressed -> {
                int most = (int) minecraft.getWindow().getGuiScale();
                int now = Mishmash.settings.f3Scale;
                Mishmash.settings.setF3Scale(now >= most ? -1 : now + 1);
                pressed.setMessage(sizeName());
            }).bounds(0, 0, BUTTON_WIDTH * 2, 16).build();
            rows.add(new Row(Component.translatable("mishmash.f3.options.text_size"), "f3_text_size", List.of(size)));
        }
        refresh();
        scroll = Mth.clamp(scroll, 0, maxScroll());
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
            for (EntryList.Status status : EntryList.Status.values()) {
                buttons.add(Button.builder(Component.empty(), pressed -> {
                    LegacyF3.entries().set(id, status);
                    refresh();
                }).bounds(0, 0, BUTTON_WIDTH, 16).build());
            }
            rows.add(new Row(Component.literal(id), id, buttons));
        }
    }

    private void refresh() {
        EntryList list = LegacyF3.entries();
        for (int i = 0; i < profileButtons.size(); i++) {
            profileButtons.get(i).active = list.profile() != EntryList.Profile.values()[i];
        }
        for (Row row : rows) {
            if (row.buttons().size() != 3) continue;
            EntryList.Status current = list.status(row.id());
            for (EntryList.Status status : EntryList.Status.values()) {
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
            int x = left + ROW_WIDTH - 2;
            for (int b = row.buttons().size() - 1; b >= 0; b--) {
                Button button = row.buttons().get(b);
                x -= button.getWidth();
                button.setX(x);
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
