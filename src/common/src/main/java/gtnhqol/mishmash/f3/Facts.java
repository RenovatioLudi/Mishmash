package gtnhqol.mishmash.f3;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Turns the game's own debug lines into the names and values that the panels line up. */
public final class Facts {

    private static final Pattern FACT = Pattern.compile("^([\\p{L}\\p{N} _\\-/]{1,28}): (.*)$");
    private static final Pattern MEMORY = Pattern.compile("^(Mem|Allocated): (.*)$");

    private Facts() {
    }

    private static final Pattern DIMENSION = Pattern.compile("^([a-z0-9_.-]+:[a-z0-9_./-]+ FC: \\d+)$");

    /** Adds {@code line} to {@code contents}, as a fact if it reads "Name: value" or is one the game words itself. */
    public static void add(Contents contents, String line) {
        if (DIMENSION.matcher(line).matches()) {
            contents.fact("Dimension", line);
            return;
        }
        if (line.startsWith("Integrated server @")) {
            contents.fact("Server", line.replace("Integrated server", "Integrated"));
            return;
        }
        Matcher match = FACT.matcher(line);
        if (!match.matches()) {
            contents.line(line);
            return;
        }
        String name = match.group(1);
        // the names modern versions use
        if (name.equals("Mem")) name = "Used";
        else if (name.equals("Allocation rate")) name = "Alloc rate";
        contents.fact(name, match.group(2));
    }

    /** The lines of a looked-at block, fluid or entity: its place and its type become facts, the rest keep order. */
    public static void addTarget(Contents contents, String line) {
        String plain = line.replaceAll("§.", "");
        if (contents.isEmpty() && plain.startsWith("Targeted ")) {
            // the panel's title says what it is; only the place is worth a row
            int colon = plain.indexOf(": ");
            if (colon > 0) contents.fact("Coordinates", plain.substring(colon + 2));
            return;
        }
        if (contents.factCount() == 1 && contents.lineCount() == 0 && line.matches("[a-z0-9_.-]+:[a-z0-9_./-]+")) {
            contents.fact("Type", line);
            return;
        }
        contents.line(line);
    }
}
