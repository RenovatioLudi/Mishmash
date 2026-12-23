package gtnhqol.mishmash.f3.api;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * For other mods on 1.20.1 and 1.21.1, which have no way of their own to add F3 entries: register one during client
 * start and it appears as a panel and in the F3 + F6 list. From 26.1 the game has this itself.
 */
public final class DebugScreenApi {

    /** Where an entry writes its text. */
    public interface Lines {
        void line(String text);

        /** A name and value, lined up with the panel's other names. */
        void fact(String name, String value);
    }

    /** Called about every frame while the entry is shown. */
    public interface Entry {
        void display(Lines lines);
    }

    /**
     * A registered entry. {@code titleKey} may be null for no title bar, {@code accent} is an RGB colour or -1 for no
     * bar.
     */
    public record Registered(String id, String titleKey, int accent, boolean right, Entry entry) {
    }

    private static final Map<String, Registered> ENTRIES = new LinkedHashMap<>();

    private DebugScreenApi() {
    }

    public static synchronized void register(String id, String titleKey, int accent, boolean right, Entry entry) {
        if (ENTRIES.putIfAbsent(id, new Registered(id, titleKey, accent, right, entry)) != null) {
            throw new IllegalArgumentException("F3 entry registered twice: " + id);
        }
    }

    public static synchronized Registered[] entries() {
        return ENTRIES.values().toArray(Registered[]::new);
    }
}
