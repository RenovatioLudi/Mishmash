package gtnhqol.mishmash.effects.client;

import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.Settings;
import gtnhqol.mishmash.client.ClientCompat;
import gtnhqol.mishmash.effects.EffectLayout;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
//#if <=1.21.1
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
//#if 26.4
import net.minecraft.client.gui.GuiPipeline;
//#elif >=26.1.2
import net.minecraft.client.renderer.RenderPipelines;
//#endif
//#if 26.1.2
import net.minecraft.client.gui.Gui;
//#elif >=26.2
import net.minecraft.client.gui.Hud;
//#endif
//#if 1.20.1
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
//#elif 1.21.1
import net.minecraft.resources.ResourceLocation;
//#else
import net.minecraft.resources.Identifier;
//#endif
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;

/** The list of your status effects with their names and time left, on the HUD. */
public final class StatusList {

    /** Set by the loader: Dashboard or InGame Info is installed, and each shows your effects itself. */
    public static boolean otherHud;
    /** Set by the loader, which lets a mod leave its effect off the HUD. */
    public static Predicate<MobEffectInstance> shownByGame = effect -> true;

    //#if 1.21.1
    private static final ResourceLocation BOX =
            ResourceLocation.withDefaultNamespace("container/inventory/effect_background_large");
    //#elif >=26.1.2
    private static final Identifier BOX = Identifier.withDefaultNamespace("container/inventory/effect_background");
    //#endif

    /** The longest each effect has been seen to have left, for the blinking. */
    private static final Map<Object, Integer> longest = new HashMap<>();

    private StatusList() {
    }

    /** Whether the list is in use; the vanilla parts it replaces stay as they are otherwise. */
    public static boolean on() {
        Settings settings = Mishmash.settings;
        return settings.statusList && (!otherHud || settings.statusListWithOtherHuds);
    }

    /** Whether vanilla's effect icons are left out, the list taking their place. */
    public static boolean hidesVanillaIcons() {
        return on() && Mishmash.settings.statusListHidesVanillaIcons;
    }

    //#if <=1.21.1
    public static void draw(GuiGraphics graphics) {
    //#else
    public static void draw(GuiGraphicsExtractor graphics) {
    //#endif
        Minecraft minecraft = Minecraft.getInstance();
        if (!on() || minecraft.player == null || hudHidden(minecraft) || debugShown(minecraft)) return;
        Settings settings = Mishmash.settings;
        Screen screen = ClientCompat.screen();
        if (screen != null && !(screen instanceof ChatScreen && settings.statusListInChat)) return;

        List<MobEffectInstance> effects = new ArrayList<>();
        for (MobEffectInstance effect : minecraft.player.getActiveEffects()) {
            if (effect.showIcon() && shownByGame.test(effect)) effects.add(effect);
        }
        longest.keySet().removeIf(type -> effects.stream().noneMatch(effect -> effect.getEffect().equals(type)));
        if (effects.isEmpty()) return;
        effects.sort(Comparator.comparingInt(StatusList::order));

        boolean background = settings.statusListBackground;
        boolean names = settings.statusListNames;
        int rowHeight = EffectLayout.rowHeight(background, names, effects.size());
        int y = EffectLayout.top(settings.statusListPosition, graphics.guiHeight(), effects.size(), rowHeight,
                settings.statusListYOffset, settings.statusListOffsetMiddle, settings.statusListBottomCenterOffset);
        for (MobEffectInstance effect : effects) {
            int left = effect.isInfiniteDuration() ? -1 : effect.getDuration();
            int most = longest.merge(effect.getEffect(), left, Math::max);
            boolean blink = EffectLayout.blinkVisible(left, most, settings.statusListBlinkSeconds);

            String name = names ? name(effect) + EffectLayout.level(effect.getAmplifier()) : "";
            EffectLayout.Row row = EffectLayout.row(settings.statusListPosition, graphics.guiWidth(),
                    minecraft.font.width(names ? name : "0:00"), y, background, names, settings.statusListXOffset,
                    settings.statusListOffsetCenter);
            if (background) box(graphics, row.boxX(), row.boxY());
            // the original blinks the icon only in the positions on the right; elsewhere it stays
            if (blink || !settings.statusListBlinkIcon || !settings.statusListPosition.endsWith("right")) {
                icon(graphics, effect, row.iconX(), row.iconY());
            }
            if (names) {
                text(graphics, "\u00a7" + settings.statusListNameColor + name, row, row.nameY());
            }
            if (blink) {
                text(graphics, "\u00a7" + settings.statusListTimeColor + time(effect), row, row.timeY());
            }
            y += rowHeight;
        }
    }

    private static boolean hudHidden(Minecraft minecraft) {
        //#if <=26.1.2
        return minecraft.options.hideGui;
        //#else
        return minecraft.gui.hud.isHidden();
        //#endif
    }

    private static boolean debugShown(Minecraft minecraft) {
        //#if 1.20.1
        return minecraft.options.renderDebug;
        //#elif 1.21.1
        return minecraft.gui.getDebugOverlay().showDebugScreen();
        //#else
        // F3 itself: showDebugScreen() is also true for hitboxes, chunk borders or any line set to always show
        return minecraft.debugEntries.isOverlayVisible();
        //#endif
    }

    private static int order(MobEffectInstance effect) {
        // 1.7.10 counted its potions from 1, as 1.20.1 still does
        //#if 1.20.1
        return EffectLayout.legacyOrder(BuiltInRegistries.MOB_EFFECT.getId(effect.getEffect()));
        //#else
        return EffectLayout.legacyOrder(BuiltInRegistries.MOB_EFFECT.getId(effect.getEffect().value()) + 1);
        //#endif
    }

    private static String name(MobEffectInstance effect) {
        //#if 1.20.1
        return effect.getEffect().getDisplayName().getString();
        //#else
        return effect.getEffect().value().getDisplayName().getString();
        //#endif
    }

    private static String time(MobEffectInstance effect) {
        //#if 1.20.1
        if (effect.isInfiniteDuration()) return MobEffectUtil.formatDuration(effect, 1.0f).getString();
        return EffectLayout.time(effect.getDuration(), 20);
        //#else
        float tickRate = Minecraft.getInstance().level.tickRateManager().tickrate();
        if (effect.isInfiniteDuration()) return MobEffectUtil.formatDuration(effect, 1.0f, tickRate).getString();
        return EffectLayout.time(effect.getDuration(), tickRate);
        //#endif
    }

    //#if <=1.21.1
    private static void box(GuiGraphics graphics, int x, int y) {
    //#else
    private static void box(GuiGraphicsExtractor graphics, int x, int y) {
    //#endif
        //#if 1.20.1
        RenderSystem.enableBlend();
        graphics.blit(AbstractContainerScreen.INVENTORY_LOCATION, x, y, 0, 166, EffectLayout.BOX_WIDTH,
                EffectLayout.BOX_HEIGHT);
        //#elif 1.21.1
        RenderSystem.enableBlend();
        graphics.blitSprite(BOX, x, y, EffectLayout.BOX_WIDTH, EffectLayout.BOX_HEIGHT);
        //#else
        sprite(graphics, BOX, x, y, EffectLayout.BOX_WIDTH, EffectLayout.BOX_HEIGHT);
        //#endif
    }

    //#if <=1.21.1
    private static void icon(GuiGraphics graphics, MobEffectInstance effect, int x, int y) {
    //#else
    private static void icon(GuiGraphicsExtractor graphics, MobEffectInstance effect, int x, int y) {
    //#endif
        //#if <=1.21.1
        RenderSystem.enableBlend();
        graphics.blit(x, y, 0, 18, 18, Minecraft.getInstance().getMobEffectTextures().get(effect.getEffect()));
        //#elif 26.1.2
        sprite(graphics, Gui.getMobEffectSprite(effect.getEffect()), x, y, 18, 18);
        //#else
        sprite(graphics, Hud.getMobEffectSprite(effect.getEffect()), x, y, 18, 18);
        //#endif
    }

    //#if <=1.21.1
    private static void text(GuiGraphics graphics, String text, EffectLayout.Row row, int y) {
    //#else
    private static void text(GuiGraphicsExtractor graphics, String text, EffectLayout.Row row, int y) {
    //#endif
        Minecraft minecraft = Minecraft.getInstance();
        int x = row.textEndsAtX() ? row.textX() - minecraft.font.width(text) : row.textX();
        //#if <=1.21.1
        graphics.drawString(minecraft.font, text, x, y, 0xFFFFFFFF, true);
        //#else
        graphics.text(minecraft.font, text, x, y, 0xFFFFFFFF, true);
        //#endif
    }

    //#if 26.4
    private static void sprite(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height) {
        graphics.blitSprite(GuiPipeline.TEXTURED, sprite, x, y, width, height);
    }
    //#elif >=26.1.2
    private static void sprite(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height);
    }
    //#endif
}
