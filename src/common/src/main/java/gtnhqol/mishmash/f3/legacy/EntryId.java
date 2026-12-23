package gtnhqol.mishmash.f3.legacy;

import gtnhqol.mishmash.f3.Panel;

/**
 * The F3 entries of 1.20.1 and 1.21.1, named as 26.x names them and listed in the order their text appears. A null
 * panel marks an overlay drawn in the world.
 */
public enum EntryId {
    GAME_VERSION(Panel.PRIORITY),
    FPS(Panel.PRIORITY),
    TPS(Panel.RENDERING),
    PLAYER_POSITION(Panel.POSITION),
    PLAYER_SECTION_POSITION(Panel.POSITION),
    PLAYER_SPEED(Panel.POSITION),
    BIOME(Panel.POSITION),
    LIGHT_LEVELS(Panel.POSITION),
    HEIGHTMAP(Panel.POSITION),
    CHUNK_RENDER_STATS(Panel.RENDERING),
    ENTITY_RENDER_STATS(Panel.RENDERING),
    PARTICLE_RENDER_STATS(Panel.RENDERING),
    POST_EFFECTS(Panel.RENDERING),
    CHUNK_SOURCE_STATS(Panel.RENDERING),
    CHUNK_GENERATION_STATS(Panel.CHUNK_GENERATION),
    ENTITY_SPAWN_COUNTS(Panel.SPAWN_COUNTS),
    LOCAL_DIFFICULTY(Panel.MISC),
    SOUND_MOOD(Panel.MISC),
    MEMORY(Panel.MEMORY),
    SYSTEM_SPECS(Panel.SYSTEM_SPECS),
    LOOKING_AT_BLOCK(Panel.LOOKING_AT_BLOCK),
    LOOKING_AT_FLUID(Panel.LOOKING_AT_FLUID),
    LOOKING_AT_ENTITY(Panel.LOOKING_AT_ENTITY),
    /** Lines other mods add to the game's left column. */
    OTHER_LEFT(Panel.OTHER_LEFT),
    OTHER_RIGHT(Panel.OTHER_RIGHT),
    HELP(Panel.HELP),

    THREE_DIMENSIONAL_CROSSHAIR("3d_crosshair"),
    ENTITY_HITBOXES,
    CHUNK_BORDERS,
    CHUNK_SECTION_VISIBILITY,
    VISUALIZE_BLOCK_LIGHT_LEVELS,
    VISUALIZE_SKY_LIGHT_LEVELS,
    VISUALIZE_SKY_LIGHT_SECTIONS,
    VISUALIZE_HEIGHTMAP,
    VISUALIZE_COLLISION_BOXES,
    VISUALIZE_SOLID_FACES,
    VISUALIZE_WATER_LEVELS,
    VISUALIZE_ENTITY_SUPPORTING_BLOCKS;

    public final Panel panel;
    public final String id;

    /** Whether "Always" is offered; lines taken over from elsewhere only show with F3. */
    boolean supportsAlways() {
        return this != OTHER_LEFT && this != OTHER_RIGHT && this != HELP;
    }

    EntryId(Panel panel) {
        this.panel = panel;
        this.id = name().toLowerCase(java.util.Locale.ROOT);
    }

    EntryId(String id) {
        this.panel = null;
        this.id = id;
    }

    EntryId() {
        this.panel = null;
        this.id = name().toLowerCase(java.util.Locale.ROOT);
    }
}
