package gtnhqol.mishmash.client;

import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.effects.EffectLayout;
import gtnhqol.mishmash.pickup.client.PickupClient;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
//#if 1.20.1
import net.minecraft.client.gui.GuiGraphics;
//#endif
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * Every setting of the config file, a page at a time, from the mod list. On/off settings are buttons, numbers are
 * text boxes. Nothing changes until the screen closes.
 */
public final class ConfigScreen extends Screen {

    private static final int ROW = 24;
    private static final int TOP = 32;

    private final Screen parent;
    /** The text of each setting as the screen has it, in the file's order. */
    private final Map<String, String> values = new LinkedHashMap<>(Mishmash.settings.values());
    private Map<String, String> before = Map.copyOf(values);
    private int page;

    public ConfigScreen(Screen parent) {
        super(Component.translatable("mishmash.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        List<String> keys = new ArrayList<>(values.keySet());
        int rows = Math.max(1, (height - TOP - 36) / ROW);
        int pages = (keys.size() + rows - 1) / rows;
        page = Math.max(0, Math.min(page, pages - 1));
        int left = width / 2 - 155;

        addRenderableWidget(new StringWidget(left, 12, 310, 9, title, font));
        for (int i = 0; i < rows && page * rows + i < keys.size(); i++) {
            addRow(keys.get(page * rows + i), left, TOP + i * ROW);
        }

        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(width / 2 - 75, height - 28, 150, 20).build());
        Button previous = Button.builder(Component.literal("<"), button -> turn(-1))
                .bounds(left, height - 28, 20, 20).build();
        previous.active = page > 0;
        addRenderableWidget(previous);
        Button next = Button.builder(Component.literal(">"), button -> turn(1))
                .bounds(left + 290, height - 28, 20, 20).build();
        next.active = page < pages - 1;
        addRenderableWidget(next);
        addRenderableWidget(new StringWidget(left + 24, height - 22, 52, 9,
                Component.translatable("mishmash.config.page", page + 1, pages), font));
    }

    private void addRow(String key, int left, int y) {
        Component name = Component.translatable("mishmash.option." + key);
        Tooltip tooltip = Tooltip.create(Component.translatable("mishmash.option." + key + ".tooltip"));
        String value = values.get(key);
        if (value.equals("true") || value.equals("false")) {
            Button toggle = Button.builder(label(name, value), button -> {
                String flipped = String.valueOf(!Boolean.parseBoolean(values.get(key)));
                values.put(key, flipped);
                button.setMessage(label(name, flipped));
            }).bounds(left, y, 310, 20).tooltip(tooltip).build();
            addRenderableWidget(toggle);
        } else if (key.equals("statusListPosition")) {
            Button next = Button.builder(position(name, value), button -> {
                List<String> all = EffectLayout.POSITIONS;
                String after = all.get((all.indexOf(values.get(key)) + 1) % all.size());
                values.put(key, after);
                button.setMessage(position(name, after));
            }).bounds(left, y, 310, 20).tooltip(tooltip).build();
            addRenderableWidget(next);
        } else {
            addRenderableWidget(new StringWidget(left, y + 6, 240, 9, name, font));
            EditBox box = new EditBox(font, left + 250, y, 60, 20, name);
            // numbers are short; class names and colours are not
            box.setMaxLength(value.matches("-?\\d{1,5}") ? 5 : 1024);
            box.setValue(value);
            box.setResponder(text -> values.put(key, text));
            box.setTooltip(tooltip);
            addRenderableWidget(box);
        }
    }

    private static Component label(Component name, String value) {
        return CommonComponents.optionNameValue(name,
                value.equals("true") ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
    }

    private static Component position(Component name, String value) {
        return CommonComponents.optionNameValue(name, Component.translatable("mishmash.position." + value));
    }

    private void turn(int by) {
        page += by;
        rebuildWidgets();
    }

    //#if 1.20.1
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    //#endif
    @Override
    public void onClose() {
        ClientCompat.setScreen(parent);
    }

    // saved here, so that a death screen or a disconnect that replaces this one loses nothing
    @Override
    public void removed() {
        // only what was touched, so that a key pressed while the screen was open keeps its effect
        Map<String, String> changes = new LinkedHashMap<>(values);
        changes.entrySet().removeIf(entry -> entry.getValue().equals(before.get(entry.getKey())));
        boolean pickedUp = Mishmash.settings.pickupIntoInventory;
        Mishmash.settings.change(changes);
        // the server keeps each player's choice, so it has to hear of a change
        if (Mishmash.settings.pickupIntoInventory != pickedUp) PickupClient.enabledChanged(Minecraft.getInstance());
        values.putAll(Mishmash.settings.values());
        before = Map.copyOf(values);
        super.removed();
    }
}
