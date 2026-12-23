package gtnhqol.mishmash.f3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.resources.Identifier;

/**
 * For 26.1 to 26.3, which have the entries and their picker but draw two plain columns: notes which entry wrote each
 * line, so the lines can go into panels. The game still gets every line.
 */
public final class Capture {

    private record Line(Panel panel, String text) {
    }

    private final List<Line> lines = new ArrayList<>();
    private final Map<String, Panel> modPanels = new HashMap<>();

    public void clear() {
        lines.clear();
    }

    /** The displayer to hand to the entry {@code entry}. */
    public DebugScreenDisplayer watch(DebugScreenDisplayer game, Identifier entry) {
        return new DebugScreenDisplayer() {
            @Override
            public void addPriorityLine(String line) {
                lines.add(new Line(Panel.PRIORITY, line));
                game.addPriorityLine(line);
            }

            @Override
            public void addLine(String line) {
                lines.add(new Line(panelForEntry(entry), line));
                game.addLine(line);
            }

            @Override
            public void addToGroup(Identifier group, Collection<String> added) {
                Panel panel = panelForGroup(group);
                for (String line : added) lines.add(new Line(panel, line));
                game.addToGroup(group, added);
            }

            @Override
            public void addToGroup(Identifier group, String line) {
                lines.add(new Line(panelForGroup(group), line));
                game.addToGroup(group, line);
            }
        };
    }

    private Panel panelForEntry(Identifier entry) {
        if (!entry.getNamespace().equals("minecraft")) return Panel.OTHER_LEFT;
        return switch (entry.getPath()) {
            case "chunk_render_stats", "chunk_source_stats", "chunk_section_status", "entity_render_stats",
                    "particle_render_stats", "tps", "simple_performance_impactors", "gpu_utilization",
                    "post_effect", "post_effects" -> Panel.RENDERING;
            case "entity_spawn_counts" -> Panel.SPAWN_COUNTS;
            default -> Panel.MISC;
        };
    }

    private Panel panelForGroup(Identifier group) {
        if (group.getNamespace().equals("minecraft")) {
            switch (group.getPath()) {
                case "position", "biome", "light", "heightmaps":
                    return Panel.POSITION;
                case "chunk_generation":
                    return Panel.CHUNK_GENERATION;
                case "memory":
                    return Panel.MEMORY;
                case "system":
                    return Panel.SYSTEM_SPECS;
                case "looking_at_block":
                    return Panel.LOOKING_AT_BLOCK;
                case "looking_at_fluid":
                    return Panel.LOOKING_AT_FLUID;
                case "looking_at_entity":
                    return Panel.LOOKING_AT_ENTITY;
                default:
                    break;
            }
        }
        // a mod's own group stays together in a panel of its own
        return modPanels.computeIfAbsent(group.toString(),
                id -> new Panel(id, null, -1, Panel.LEFT, 600 + modPanels.size()));
    }

    /**
     * Fills {@code sheet} from the recorded lines, then from whatever else is in the game's two columns: its help
     * lines, and lines a mod put there itself.
     */
    public void fill(Sheet sheet, List<String> left, List<String> right) {
        sheet.clear();
        Map<String, Integer> recorded = new HashMap<>();
        for (Line line : lines) {
            if (line.text().isEmpty()) continue;
            recorded.merge(line.text(), 1, Integer::sum);
            Contents contents = sheet.panel(line.panel());
            Panel panel = line.panel();
            if (panel == Panel.LOOKING_AT_BLOCK || panel == Panel.LOOKING_AT_FLUID
                    || panel == Panel.LOOKING_AT_ENTITY) {
                Facts.addTarget(contents, line.text());
            } else if (panel == Panel.PRIORITY || panel == Panel.MISC) {
                contents.line(line.text());
            } else {
                Facts.add(contents, line.text());
            }
        }
        boolean secondHelpLine = false;
        for (String line : left) {
            if (line.isEmpty() || take(recorded, line)) continue;
            if (secondHelpLine || line.startsWith("Debug charts:") || line.startsWith("To edit:")) {
                sheet.panel(Panel.HELP).line(line);
                secondHelpLine = !secondHelpLine && line.startsWith("Debug charts:");
            } else {
                sheet.panel(Panel.OTHER_LEFT).line(line);
            }
        }
        for (String line : right) {
            if (!line.isEmpty() && !take(recorded, line)) sheet.panel(Panel.OTHER_RIGHT).line(line);
        }
    }

    private static boolean take(Map<String, Integer> recorded, String line) {
        Integer count = recorded.get(line);
        if (count == null) return false;
        if (count == 1) recorded.remove(line);
        else recorded.put(line, count - 1);
        return true;
    }
}
