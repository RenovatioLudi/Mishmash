package gtnhqol.mishmash.f3.legacy;

import com.mojang.blaze3d.vertex.PoseStack;
import gtnhqol.mishmash.f3.F3;
import gtnhqol.mishmash.f3.mixin.DebugRendererAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;

/**
 * The world overlays in the F3 + F6 list. The game has had the drawing code all along with nothing to switch most of it
 * on.
 */
public final class Overlays {

    private static final int MAX_LABELS = 4096;

    private static boolean hitboxes;
    private static boolean borders;
    private static boolean sections;

    private Overlays() {
    }

    private static boolean on(EntryId id) {
        return LegacyF3.entries().enabled(id.id, LegacyF3.overlayOpen());
    }

    /** Called with each frame of the world. */
    public static void render(DebugRenderer renderers, PoseStack pose, MultiBufferSource.BufferSource buffers,
            double x, double y, double z) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        // with the panels off, what the list had switched on is switched off again
        boolean allowed = F3.panelsOn() && !mc.showOnlyReducedInfo();
        try {
            applySwitches(mc, renderers, allowed);
            if (!allowed) return;
            if (on(EntryId.VISUALIZE_WATER_LEVELS)) renderers.waterDebugRenderer.render(pose, buffers, x, y, z);
            if (on(EntryId.VISUALIZE_HEIGHTMAP)) renderers.heightMapRenderer.render(pose, buffers, x, y, z);
            if (on(EntryId.VISUALIZE_COLLISION_BOXES)) renderers.collisionBoxRenderer.render(pose, buffers, x, y, z);
            if (on(EntryId.VISUALIZE_ENTITY_SUPPORTING_BLOCKS)) {
                renderers.supportBlockRenderer.render(pose, buffers, x, y, z);
            }
            if (on(EntryId.VISUALIZE_SOLID_FACES)) renderers.solidFaceRenderer.render(pose, buffers, x, y, z);
            if (on(EntryId.VISUALIZE_SKY_LIGHT_LEVELS)) lightLevels(mc, pose, buffers, true);
            if (on(EntryId.VISUALIZE_SKY_LIGHT_SECTIONS)) {
                renderers.skyLightSectionDebugRenderer.render(pose, buffers, x, y, z);
            }
            if (on(EntryId.VISUALIZE_BLOCK_LIGHT_LEVELS)) lightLevels(mc, pose, buffers, false);
        } catch (Exception e) {
            F3.disable(e);
        }
    }

    /** The overlays the game draws itself are switched on and off when their entry changes. */
    private static void applySwitches(Minecraft mc, DebugRenderer renderers, boolean allowed) {
        boolean wantHitboxes = allowed && on(EntryId.ENTITY_HITBOXES);
        if (wantHitboxes != hitboxes) {
            hitboxes = wantHitboxes;
            mc.getEntityRenderDispatcher().setRenderHitBoxes(wantHitboxes);
        }
        boolean wantBorders = allowed && on(EntryId.CHUNK_BORDERS);
        if (wantBorders != borders) {
            borders = wantBorders;
            if (((DebugRendererAccessor) renderers).mishmash$chunkBorders() != wantBorders) {
                renderers.switchRenderChunkborder();
            }
        }
        boolean wantSections = allowed && on(EntryId.CHUNK_SECTION_VISIBILITY);
        if (wantSections != sections) {
            sections = wantSections;
            //#if 1.20.1
            mc.chunkVisibility = wantSections;
            //#else
            mc.sectionVisibility = wantSections;
            //#endif
        }
    }

    /** F3 + B or F3 + G was pressed: the game has flipped the switch, so the entry follows. */
    public static void follow(EntryId id, boolean nowOn) {
        if (id == EntryId.ENTITY_HITBOXES) hitboxes = nowOn;
        else borders = nowOn;
        LegacyF3.entries().override(id.id, nowOn ? EntryList.Status.ALWAYS_ON : EntryList.Status.NEVER);
    }

    /**
     * Light levels as numbers over the nearest blocks, in Angelica's colours. Sky light is listed where it is less than
     * full, block light where there is any.
     */
    private static void lightLevels(Minecraft mc, PoseStack pose, MultiBufferSource buffers, boolean sky) {
        if (mc.player == null || sky && !mc.level.dimensionType().hasSkyLight()) return;
        int unlit = sky ? 15 : 0;
        int left = MAX_LABELS;
        for (BlockPos pos : BlockPos.withinManhattan(mc.player.blockPosition(), 10, 10, 10)) {
            int light = mc.level.getBrightness(sky ? LightLayer.SKY : LightLayer.BLOCK, pos);
            if (light == unlit || mc.level.getBlockState(pos).isSolidRender(mc.level, pos)) continue;
            float level = light / 15F;
            int colour = sky ? 0x0000FF | Math.round(255 * level) << 8
                    : 0xAA0000 + (Math.round(0x55 * level) << 16) | Math.round(255 * level) << 8;
            DebugRenderer.renderFloatingText(pose, buffers, String.valueOf(light), pos.getX() + 0.5,
                    pos.getY() + (sky ? 0.25 : 0.5), pos.getZ() + 0.5, 0xFF000000 | colour);
            if (--left == 0) return;
        }
    }
}
