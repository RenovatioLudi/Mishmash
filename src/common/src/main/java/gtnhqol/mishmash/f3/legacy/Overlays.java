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
        if (!F3.panelsOn() || mc.level == null) return;
        boolean allowed = !mc.showOnlyReducedInfo();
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
            if (on(EntryId.VISUALIZE_SKY_LIGHT_LEVELS)) renderers.lightDebugRenderer.render(pose, buffers, x, y, z);
            if (on(EntryId.VISUALIZE_SKY_LIGHT_SECTIONS)) {
                renderers.skyLightSectionDebugRenderer.render(pose, buffers, x, y, z);
            }
            if (on(EntryId.VISUALIZE_BLOCK_LIGHT_LEVELS)) blockLight(mc, pose, buffers);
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
        LegacyF3.entries().set(id.id, nowOn ? EntryList.Status.ALWAYS_ON : EntryList.Status.NEVER);
    }

    /** Block light over the blocks around the player, as the game's sky light overlay shows sky light. */
    private static void blockLight(Minecraft mc, PoseStack pose, MultiBufferSource buffers) {
        if (mc.player == null) return;
        BlockPos centre = mc.player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(centre.offset(-10, -10, -10), centre.offset(10, 10, 10))) {
            int light = mc.level.getBrightness(LightLayer.BLOCK, pos);
            if (light <= 0 || mc.level.getBlockState(pos).canOcclude()) continue;
            int colour = 0xFF0000 | (int) (255 * light / 15F) << 8;
            DebugRenderer.renderFloatingText(pose, buffers, String.valueOf(light), pos.getX() + 0.5,
                    pos.getY() + 0.25, pos.getZ() + 0.5, 0xFF000000 | colour);
        }
    }
}
