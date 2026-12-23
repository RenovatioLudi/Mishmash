package gtnhqol.mishmash.f3.legacy;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Sorts the game's two columns of debug lines into entries, so each can be shown in its panel or switched off. The
 * values stay the game's own, and any line it does not know (another mod's) goes to "Other". Nothing here touches the
 * game, so it can be tested on its own.
 */
public final class LineSorter {

    /** A line ({@code name} null) or a fact. */
    public record Item(String name, String value) {
    }

    private static final Pattern FPS = Pattern.compile("^\\d+ fps.*");
    private static final Pattern DIMENSION = Pattern.compile("^([a-z0-9_.-]+:[a-z0-9_./-]+) FC: (\\d+)$");
    private static final Pattern BLOCK = Pattern.compile("^Block: (-?\\d+ -?\\d+ -?\\d+)(?: \\[(-?\\d+ -?\\d+ -?\\d+)])?$");
    private static final Pattern PARTICLES = Pattern.compile("^P: (\\d+)\\. T: (\\d+)$");

    private final Map<EntryId, List<Item>> entries = new EnumMap<>(EntryId.class);
    private Item dimension;

    public Map<EntryId, List<Item>> entries() {
        return entries;
    }

    private static final List<String> MEMORY_ORDER = List.of("Used", "Allocated", "Alloc rate");

    public static LineSorter sort(List<String> left, List<String> right) {
        LineSorter sorter = new LineSorter();
        sorter.left(left);
        sorter.right(right);
        if (sorter.dimension != null) sorter.add(EntryId.PLAYER_POSITION, sorter.dimension);
        // Angelica lists the memory held before the rate it is filled at
        List<Item> memory = sorter.entries.get(EntryId.MEMORY);
        if (memory != null) memory.sort(Comparator.comparingInt(item -> MEMORY_ORDER.indexOf(item.name()) & 0xFF));
        return sorter;
    }

    private void add(EntryId entry, Item item) {
        entries.computeIfAbsent(entry, id -> new ArrayList<>()).add(item);
    }

    private void line(EntryId entry, String line) {
        add(entry, new Item(null, line));
    }

    private void fact(EntryId entry, String name, String value) {
        add(entry, new Item(name, value.strip()));
    }

    /** A "Name: value" line as a fact under {@code name}. */
    private void named(EntryId entry, String name, String line) {
        fact(entry, name, line.substring(line.indexOf(':') + 1));
    }

    private void left(List<String> lines) {
        // the chunk generator's lines have no common prefix; they follow the biome and difficulty
        boolean generation = false;
        for (String line : lines) {
            if (line == null || line.isEmpty()) {
                generation = false;
                continue;
            }
            Matcher match;
            if (line.startsWith("Minecraft ")) {
                line(EntryId.GAME_VERSION, line);
            } else if (FPS.matcher(line).matches()) {
                line(EntryId.FPS, line);
            } else if (line.startsWith("Integrated server")) {
                fact(EntryId.TPS, "Server", line.replace("Integrated server", "Integrated"));
            } else if (line.startsWith("\"") && line.contains(" server") && line.endsWith(" rx")) {
                fact(EntryId.TPS, "Server", line);
            } else if (line.startsWith("C: ")) {
                named(EntryId.CHUNK_RENDER_STATS, "Chunks", line);
            } else if (line.startsWith("E: ")) {
                named(EntryId.ENTITY_RENDER_STATS, "Entities", line);
            } else if ((match = PARTICLES.matcher(line)).matches()) {
                fact(EntryId.PARTICLE_RENDER_STATS, "Particles", match.group(1));
                fact(EntryId.PARTICLE_RENDER_STATS, "Loaded Entities", match.group(2));
            } else if (line.startsWith("Chunks[C]")) {
                fact(EntryId.CHUNK_SOURCE_STATS, "Client Chunks", line.substring(9));
            } else if (line.startsWith("Chunks[S]")) {
                fact(EntryId.CHUNK_SOURCE_STATS, "Server Chunks", line.substring(9));
            } else if ((match = DIMENSION.matcher(line)).matches()) {
                dimension = new Item("Dimension", match.group(1) + " (FC: " + match.group(2) + ")");
            } else if (line.startsWith("Chunk-relative: ")) {
                named(EntryId.PLAYER_SECTION_POSITION, "Section-Relative", line);
            } else if ((match = BLOCK.matcher(line)).matches()) {
                fact(EntryId.PLAYER_POSITION, "Block", match.group(1));
                if (match.group(2) != null) {
                    fact(EntryId.PLAYER_SECTION_POSITION, "Section-Relative", match.group(2));
                }
            } else if (line.startsWith("XYZ: ")) {
                named(EntryId.PLAYER_POSITION, "XYZ", line);
            } else if (line.startsWith("Chunk: ")) {
                named(EntryId.PLAYER_POSITION, "Chunk", line);
            } else if (line.startsWith("Facing: ")) {
                named(EntryId.PLAYER_POSITION, "Facing", line);
            } else if (line.startsWith("Client Light: ")) {
                named(EntryId.LIGHT_LEVELS, "Client Light", line);
            } else if (line.startsWith("Server Light: ")) {
                named(EntryId.LIGHT_LEVELS, "Server Light", line);
            } else if (line.equals("Waiting for chunk...")) {
                line(EntryId.LIGHT_LEVELS, line);
            } else if (line.startsWith("CH ")) {
                fact(EntryId.HEIGHTMAP, "Client Heights", line.substring(3));
            } else if (line.startsWith("SH ")) {
                fact(EntryId.HEIGHTMAP, "Server Heights", line.substring(3));
            } else if (line.startsWith("Biome: ")) {
                named(EntryId.BIOME, "Biome", line);
                generation = true;
            } else if (line.startsWith("Blending: ")) {
                named(EntryId.BIOME, "Blending", line);
                generation = true;
            } else if (line.startsWith("Local Difficulty: ")) {
                named(EntryId.LOCAL_DIFFICULTY, "Local Difficulty", line);
                generation = true;
            } else if (line.startsWith("SC: ")) {
                line(EntryId.ENTITY_SPAWN_COUNTS, line);
                generation = false;
            } else if (line.startsWith("Shader: ")) {
                named(EntryId.POST_EFFECTS, "Post Effect", line);
                generation = false;
            } else if (line.startsWith("Sounds: ")) {
                named(EntryId.SOUND_MOOD, "Sounds", line);
                generation = false;
            } else if (line.startsWith("Debug: Pie") || line.startsWith("Debug charts:") || line.startsWith("For help:")) {
                line(EntryId.HELP, line);
            } else {
                line(generation ? EntryId.CHUNK_GENERATION_STATS : EntryId.OTHER_LEFT, line);
            }
        }
    }

    private void right(List<String> lines) {
        // the entry that lines without a prefix of their own still belong to, until a blank line
        EntryId block = null;
        for (String line : lines) {
            if (line == null || line.isEmpty()) {
                block = null;
                continue;
            }
            String plain = line.replaceAll("§.", "");
            if (plain.startsWith("Java: ")) {
                named(EntryId.SYSTEM_SPECS, "Java", line);
            } else if (line.startsWith("Mem: ")) {
                named(EntryId.MEMORY, "Used", line);
                block = EntryId.MEMORY;
            } else if (line.startsWith("Allocation rate: ")) {
                named(EntryId.MEMORY, "Alloc rate", line);
                block = EntryId.MEMORY;
            } else if (line.startsWith("Allocated: ")) {
                named(EntryId.MEMORY, "Allocated", line);
                block = EntryId.MEMORY;
            } else if (line.startsWith("CPU: ")) {
                named(EntryId.SYSTEM_SPECS, "CPU", line);
            } else if (line.startsWith("Display: ")) {
                named(EntryId.SYSTEM_SPECS, "Display", line);
                block = EntryId.SYSTEM_SPECS;
            } else if (plain.startsWith("Targeted Block")) {
                block = target(EntryId.LOOKING_AT_BLOCK, plain);
            } else if (plain.startsWith("Targeted Fluid")) {
                block = target(EntryId.LOOKING_AT_FLUID, plain);
            } else if (plain.startsWith("Targeted Entity")) {
                block = target(EntryId.LOOKING_AT_ENTITY, plain);
            } else if (block == EntryId.SYSTEM_SPECS && !has(block, "GPU")) {
                // under "Display:" come the graphics card and the OpenGL version
                fact(block, "GPU", line);
            } else if (block == EntryId.SYSTEM_SPECS && !has(block, "OpenGL")) {
                fact(block, "OpenGL", line);
            } else {
                line(block != null ? block : EntryId.OTHER_RIGHT, line);
            }
        }
    }

    private boolean has(EntryId entry, String name) {
        return entries.getOrDefault(entry, List.of()).stream().anyMatch(item -> name.equals(item.name()));
    }

    private EntryId target(EntryId entry, String header) {
        int colon = header.indexOf(": ");
        if (colon > 0) fact(entry, "Coordinates", header.substring(colon + 2));
        return entry;
    }
}
