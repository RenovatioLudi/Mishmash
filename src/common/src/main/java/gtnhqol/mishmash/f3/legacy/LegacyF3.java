package gtnhqol.mishmash.f3.legacy;

import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.f3.Canvas;
import gtnhqol.mishmash.f3.Contents;
import gtnhqol.mishmash.f3.F3;
import gtnhqol.mishmash.f3.Facts;
import gtnhqol.mishmash.f3.Panel;
import gtnhqol.mishmash.f3.Sheet;
import gtnhqol.mishmash.f3.api.DebugScreenApi;
import gtnhqol.mishmash.f3.mixin.OverlayInvoker;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;

/** The F3 screen of 1.20.1 and 1.21.1: the game's lines, sorted into entries and shown as panels. */
public final class LegacyF3 {

    private static final int CHART_HEIGHT = 69;

    private static final Sheet SHEET = new Sheet();
    private static final Map<String, Panel> MOD_PANELS = new HashMap<>();
    private static EntryList entries;

    private LegacyF3() {
    }

    public static EntryList entries() {
        if (entries == null) {
            entries = new EntryList(Minecraft.getInstance().gameDirectory.toPath().resolve("config")
                    .resolve(Mishmash.MODID + "-f3.json"));
        }
        return entries;
    }

    public static boolean overlayOpen() {
        //#if 1.20.1
        return Minecraft.getInstance().options.renderDebug;
        //#else
        return Minecraft.getInstance().getDebugOverlay().showDebugScreen();
        //#endif
    }

    /**
     * Draws the panels for the two columns the game was about to draw. False when the panels are off, so the game draws
     * its own.
     */
    public static boolean draw(GuiGraphics graphics, List<String> left, List<String> right) {
        if (!F3.panelsOn()) return false;
        try {
            fill(LineSorter.sort(left, right), true);
            Minecraft mc = Minecraft.getInstance();
            //#if 1.20.1
            int leftReserve = mc.options.renderFpsChart ? CHART_HEIGHT : 0;
            int rightReserve = mc.options.renderFpsChart && mc.hasSingleplayerServer() ? CHART_HEIGHT : 0;
            //#else
            boolean fps = mc.getDebugOverlay().showFpsCharts();
            boolean network = mc.getDebugOverlay().showNetworkCharts();
            int leftReserve = fps || network && !mc.isLocalServer() ? CHART_HEIGHT : 0;
            int rightReserve = fps && mc.hasSingleplayerServer() || network ? CHART_HEIGHT : 0;
            //#endif
            SHEET.draw(new Canvas(graphics), leftReserve, rightReserve, false);
            return true;
        } catch (Exception e) {
            F3.disable(e);
            return false;
        }
    }

    /** With F3 closed: the entries set to "Always". Called once a frame after the HUD. */
    public static void drawAlwaysOn(GuiGraphics graphics, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        if (!F3.panelsOn() || mc.level == null || mc.player == null || mc.options.hideGui || overlayOpen()
                || mc.getCameraEntity() == null || !entries().anyTextAlwaysOn()) {
            return;
        }
        try {
            OverlayInvoker overlay = (OverlayInvoker) mishmash$overlay(mc);
            overlay.mishmash$setBlock(mc.getCameraEntity().pick(20.0, 0F, false));
            overlay.mishmash$setLiquid(mc.getCameraEntity().pick(20.0, 0F, true));
            fill(LineSorter.sort(overlay.mishmash$gameInformation(), overlay.mishmash$systemInformation()), false);
            SHEET.draw(new Canvas(graphics), 0, 0, true);
        } catch (Exception e) {
            F3.disable(e);
        }
    }

    private static Object mishmash$overlay(Minecraft mc) {
        //#if 1.20.1
        return ((gtnhqol.mishmash.f3.mixin.GuiAccessor) mc.gui).mishmash$debugOverlay();
        //#else
        return mc.getDebugOverlay();
        //#endif
    }

    private static void fill(LineSorter sorted, boolean open) {
        Minecraft mc = Minecraft.getInstance();
        EntryList list = entries();
        SHEET.clear();
        for (EntryId id : EntryId.values()) {
            if (id.panel == null || !list.enabled(id.id, open)) continue;
            Contents contents = SHEET.panel(id.panel);
            if (id == EntryId.HELP) {
                if (open) contents.line("F3 + F6 = Edit debug options");
            }
            if (id == EntryId.PLAYER_SPEED) {
                speed(contents, mc.player);
                continue;
            }
            for (LineSorter.Item item : sorted.entries().getOrDefault(id, List.of())) {
                if (item.name() != null) {
                    contents.fact(item.name(), item.value());
                } else if (id == EntryId.LOOKING_AT_BLOCK || id == EntryId.LOOKING_AT_FLUID
                        || id == EntryId.LOOKING_AT_ENTITY) {
                    Facts.addTarget(contents, item.value());
                } else {
                    contents.line(item.value());
                }
            }
        }
        for (DebugScreenApi.Registered mod : DebugScreenApi.entries()) {
            if (!list.enabled(mod.id(), open)) continue;
            Panel panel = MOD_PANELS.computeIfAbsent(mod.id(), id -> new Panel(id, mod.titleKey(), mod.accent(),
                    mod.right() ? Panel.RIGHT : Panel.LEFT, 700 + MOD_PANELS.size()));
            Contents contents = SHEET.panel(panel);
            mod.entry().display(new DebugScreenApi.Lines() {
                @Override
                public void line(String text) {
                    contents.line(text);
                }

                @Override
                public void fact(String name, String value) {
                    contents.fact(name, value);
                }
            });
        }
    }

    private static void speed(Contents contents, LocalPlayer player) {
        if (player == null || Minecraft.getInstance().showOnlyReducedInfo()) return;
        double x = player.getX() - player.xOld;
        double y = player.getY() - player.yOld;
        double z = player.getZ() - player.zOld;
        contents.fact("Speed", String.format(Locale.ROOT, "%.3f blocks/tick", Math.sqrt(x * x + y * y + z * z)));
        contents.fact("Walk/Fly", String.format(Locale.ROOT, "%.3f / %.3f", player.getAbilities().getWalkingSpeed(),
                player.getAbilities().getFlyingSpeed()));
        contents.fact("On Ground", Boolean.toString(player.onGround()));
    }
}
