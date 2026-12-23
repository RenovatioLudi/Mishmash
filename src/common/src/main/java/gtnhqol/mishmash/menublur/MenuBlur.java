package gtnhqol.mishmash.menublur;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.Settings;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.InBedChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.PostPass;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.slf4j.Logger;

/**
 * Blurs the world behind open menus and fades in a background gradient, as Angelica does in GT New Horizons.
 *
 * <p>Based on Angelica's MenuBlur, which is based on Blur by tterrag (MIT, see THIRD_PARTY_NOTICES.md). The blur runs on
 * half-size copies of the screen, which is much cheaper and looks the same once blurred.
 */
public final class MenuBlur {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final String SCREENS = "net.minecraft.client.gui.screens.";

    private static boolean available;
    private static int strength;
    private static int fadeMillis;
    /** The text of the settings that need reading, so it is only done when one changes. */
    private static String excludedText;
    private static String topText;
    private static String bottomText;
    private static Integer topColor;
    private static Integer bottomColor;
    private static final Set<String> excluded = new HashSet<>();

    private static boolean blurring;
    private static long fadeStart;
    private static RenderTarget first;
    private static RenderTarget second;
    private static PostPass horizontal;
    private static PostPass vertical;
    private static PostPass copy;
    private static int sourceWidth;
    private static int sourceHeight;

    private MenuBlur() {
    }

    /**
     * Call once from each loader's client start. Without this, or if another blur mod is installed
     * ({@code otherBlurMod}), nothing is blurred.
     */
    public static void init(boolean otherBlurMod) {
        available = !otherBlurMod;
    }

    // read every frame, so that a change on the config screen applies at once
    private static void readSettings() {
        Settings settings = Mishmash.settings;
        strength = settings.menuBlurRadius;
        fadeMillis = settings.menuBlurFadeTime;
        if (!settings.menuBlurExcludedScreens.equals(excludedText)) {
            excludedText = settings.menuBlurExcludedScreens;
            excluded.clear();
            for (String name : excludedText.split(",")) excluded.add(name.trim());
        }
        if (!settings.menuBlurGradientTopColor.equals(topText)) {
            topText = settings.menuBlurGradientTopColor;
            topColor = color("menuBlurGradientTopColor", topText);
        }
        if (!settings.menuBlurGradientBottomColor.equals(bottomText)) {
            bottomText = settings.menuBlurGradientBottomColor;
            bottomColor = color("menuBlurGradientBottomColor", bottomText);
        }
    }

    // by name, so a screen from a mod that is not installed can be listed too
    private static boolean isExcluded(Screen screen) {
        if (excluded.contains(screen.getClass().getName())) return true;
        // a released Fabric game renames its classes, so the two chat screens are matched by type as well
        if (screen.getClass() == ChatScreen.class) return excluded.contains(SCREENS + "ChatScreen");
        return screen.getClass() == InBedChatScreen.class && excluded.contains(SCREENS + "InBedChatScreen");
    }

    private static Integer color(String setting, String text) {
        try {
            return Integer.parseUnsignedInt(text, 16);
        } catch (NumberFormatException e) {
            LOGGER.warn("{} is not AARRGGBB, keeping the game's colour", setting);
            return null;
        }
    }

    /** Called after the world is drawn, before the HUD and the open screen. */
    public static void render(float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        readSettings();
        boolean wanted = available && Mishmash.settings.menuBlur && mc.level != null && mc.screen != null
                && !isExcluded(mc.screen);
        if (wanted && !blurring) fadeStart = Util.getMillis();
        blurring = wanted;
        if (!blurring) return;
        // the radius grows with the fade, so the blur gets stronger over the first moments
        int radius = (int) (strength * progress());
        if (radius < 1) return;

        RenderTarget main = mc.getMainRenderTarget();
        int filter = main.filterMode;
        try {
            prepare(mc, main);
            // the same state the game sets before its own post effects; the passes do not set it themselves
            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
            RenderSystem.resetTextureMatrix();
            // linear filtering makes each half-size pixel average the screen pixels it covers
            main.setFilterMode(GL11.GL_LINEAR);
            // a half-size pixel covers two screen pixels, so half the radius is the same strength
            run(horizontal, first, radius * 0.5F, 1F / first.width, 0F, partialTick);
            run(vertical, second, radius * 0.5F, 0F, 1F / second.height, partialTick);
            // The shader writes solid colour with the same blend setting as the game's GUI shaders. A different one
            // would be remembered and make the next HUD layer drop its own blending (a black vignette).
            run(copy, main, 0F, 0F, 0F, partialTick);
        } catch (IOException | RuntimeException e) {
            LOGGER.error("The menu blur failed and is off until the game restarts", e);
            available = false;
            blurring = false;
        } finally {
            main.setFilterMode(filter);
            main.bindWrite(true);
        }
    }

    private static void run(PostPass pass, RenderTarget out, float radius, float x, float y, float partialTick) {
        pass.getEffect().safeGetUniform("Radius").set(radius);
        pass.getEffect().safeGetUniform("BlurDir").set(x, y);
        pass.process(partialTick);
    }

    private static void prepare(Minecraft mc, RenderTarget main) throws IOException {
        if (copy != null && main.width == sourceWidth && main.height == sourceHeight) return;
        close();
        int width = Math.max((main.width + 1) / 2, 1);
        int height = Math.max((main.height + 1) / 2, 1);
        first = new TextureTarget(width, height, false, Minecraft.ON_OSX);
        second = new TextureTarget(width, height, false, Minecraft.ON_OSX);
        first.setFilterMode(GL11.GL_LINEAR);
        second.setFilterMode(GL11.GL_LINEAR);
        horizontal = pass(mc, main, first);
        vertical = pass(mc, first, second);
        copy = pass(mc, second, main);
        sourceWidth = main.width;
        sourceHeight = main.height;
    }

    private static PostPass pass(Minecraft mc, RenderTarget in, RenderTarget out) throws IOException {
        PostPass pass = new PostPass(mc.getResourceManager(), "mishmash_menu_blur", in, out);
        pass.setOrthoMatrix(new Matrix4f().setOrtho(0F, out.width, 0F, out.height, 0.1F, 1000F));
        return pass;
    }

    /** Drops the shader and buffers; they are made again when next needed. */
    public static void close() {
        if (horizontal != null) horizontal.close();
        if (vertical != null) vertical.close();
        if (copy != null) copy.close();
        if (first != null) first.destroyBuffers();
        if (second != null) second.destroyBuffers();
        horizontal = null;
        vertical = null;
        copy = null;
        first = null;
        second = null;
    }

    public static int topColor(int vanilla) {
        return blurring && topColor != null ? faded(topColor) : vanilla;
    }

    public static int bottomColor(int vanilla) {
        return blurring && bottomColor != null ? faded(bottomColor) : vanilla;
    }

    private static int faded(int color) {
        float progress = progress();
        int result = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            result |= (int) ((color >>> shift & 0xFF) * progress) << shift;
        }
        return result;
    }

    private static float progress() {
        return fadeMillis <= 0 ? 1F : Math.min((Util.getMillis() - fadeStart) / (float) fadeMillis, 1F);
    }
}
