package gtnhqol.mishmash.f3.legacy;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import gtnhqol.mishmash.Mishmash;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Which entries show, as 26.x keeps them: each one always, only with F3 open, or never, with two ready-made profiles.
 * Saved in config/mishmash-f3.json.
 */
public final class EntryList {

    public enum Status { NEVER, IN_OVERLAY, ALWAYS_ON }

    public enum Profile { DEFAULT, PERFORMANCE }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /** The saved file: a profile, or each entry that was set by hand. */
    private static final class Saved {
        Profile profile;
        Map<String, Status> custom;
    }

    private final Map<String, Status> statuses = new HashMap<>();
    private final Path file;
    private Profile profile;

    public EntryList(Path file) {
        this.file = file;
        load();
    }

    private void load() {
        try {
            if (Files.exists(file)) {
                Saved saved = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), Saved.class);
                if (saved != null && saved.profile == null && saved.custom != null) {
                    // an entry added since the file was written starts as in the default profile
                    for (EntryId entry : EntryId.values()) statuses.put(entry.id, defaultStatus(entry));
                    saved.custom.forEach((id, status) -> {
                        if (status != null) statuses.put(id, status);
                    });
                    return;
                }
                if (saved != null && saved.profile != null) {
                    apply(saved.profile);
                    return;
                }
            }
        } catch (IOException | JsonParseException e) {
            Mishmash.LOGGER.warn("Could not read {}, using the default profile", file, e);
        }
        apply(Profile.DEFAULT);
    }

    private static Status defaultStatus(EntryId entry) {
        return entry.panel != null || entry == EntryId.THREE_DIMENSIONAL_CROSSHAIR ? Status.IN_OVERLAY : Status.NEVER;
    }

    private void apply(Profile chosen) {
        profile = chosen;
        statuses.clear();
        for (EntryId entry : EntryId.values()) {
            Status status = defaultStatus(entry);
            if (chosen == Profile.PERFORMANCE) {
                status = switch (entry) {
                    case FPS -> Status.ALWAYS_ON;
                    case TPS, MEMORY -> Status.IN_OVERLAY;
                    default -> Status.NEVER;
                };
            }
            statuses.put(entry.id, status);
        }
    }

    public Profile profile() {
        return profile;
    }

    public void load(Profile chosen) {
        apply(chosen);
        save();
    }

    /** Entries registered by other mods start as shown with F3. */
    public Status status(String id) {
        Status status = statuses.get(id);
        if (status != null) return status;
        return profile == Profile.PERFORMANCE ? Status.NEVER : Status.IN_OVERLAY;
    }

    public void set(String id, Status status) {
        if (status(id) == status) return;
        statuses.put(id, status);
        profile = null;
        save();
    }

    public boolean enabled(String id, boolean overlayOpen) {
        Status status = status(id);
        return status == Status.ALWAYS_ON || status == Status.IN_OVERLAY && overlayOpen;
    }

    public boolean anyTextAlwaysOn() {
        for (Map.Entry<String, Status> entry : statuses.entrySet()) {
            if (entry.getValue() != Status.ALWAYS_ON) continue;
            boolean overlay = false;
            for (EntryId id : EntryId.values()) overlay |= id.panel == null && id.id.equals(entry.getKey());
            if (!overlay) return true;
        }
        return false;
    }

    private void save() {
        Saved saved = new Saved();
        saved.profile = profile;
        if (profile == null) saved.custom = new java.util.TreeMap<>(statuses);
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Files.writeString(file, GSON.toJson(saved), StandardCharsets.UTF_8);
        } catch (IOException e) {
            Mishmash.LOGGER.warn("Could not save {}", file, e);
        }
    }
}
