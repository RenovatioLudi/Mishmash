package gtnhqol.mishmash.f3;

/**
 * One panel of the F3 screen. {@code titleKey} is null for a panel without a title bar and {@code accent} is -1 for one
 * without a coloured bar at the screen edge. {@code order} sorts the panels before they are placed in their column.
 */
public record Panel(String id, String titleKey, int accent, int side, int order) {

    public static final int LEFT = 0;
    public static final int RIGHT = 1;

    // names, colours, columns and order as in Angelica
    public static final Panel PRIORITY = new Panel("priority", null, -1, LEFT, 0);
    public static final Panel RENDERING = builtin("rendering", 0xF0B0A0, LEFT, 100);
    public static final Panel POSITION = builtin("position", 0xFFFFFF, LEFT, 200);
    public static final Panel CHUNK_GENERATION = builtin("chunk_generation", 0x99FFAA, LEFT, 300);
    public static final Panel SPAWN_COUNTS = builtin("spawn_counts", 0xFF4444, LEFT, 400);
    public static final Panel MISC = new Panel("misc", null, -1, LEFT, 500);
    public static final Panel OTHER_LEFT = new Panel("other_left", "mishmash.f3.group.other", -1, LEFT, 800);
    public static final Panel HELP = new Panel("help", "mishmash.f3.group.help", -1, LEFT, 1000);
    public static final Panel MEMORY = builtin("memory", 0xFF9B00, RIGHT, 100);
    public static final Panel SYSTEM_SPECS = builtin("system_specs", 0xFF0000, RIGHT, 200);
    public static final Panel OTHER_RIGHT = new Panel("other_right", "mishmash.f3.group.other", -1, RIGHT, 800);
    public static final Panel LOOKING_AT_BLOCK = builtin("looking_at_block", 0xCC00FF, RIGHT, 900);
    public static final Panel LOOKING_AT_FLUID = builtin("looking_at_fluid", 0xFFCC00, RIGHT, 910);
    public static final Panel LOOKING_AT_ENTITY = builtin("looking_at_entity", 0x00FFCC, RIGHT, 920);

    private static Panel builtin(String id, int accent, int side, int order) {
        return new Panel(id, "mishmash.f3.group." + id, accent, side, order);
    }
}
