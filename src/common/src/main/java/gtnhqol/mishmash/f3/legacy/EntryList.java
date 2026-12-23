package gtnhqol.mishmash.f3.legacy;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.f3.api.DebugScreenApi;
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
    /** Set by F3 + B and F3 + G: on top of the saved choice until the game closes, as in Angelica. */
    private final Map<String, Status> overrides = new HashMap<>();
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
        for (EntryId entry : EntryId.values()) statuses.put(entry.id, profileStatus(entry, chosen));
    }

    private static Status profileStatus(EntryId entry, Profile chosen) {
        if (chosen == Profile.DEFAULT) return defaultStatus(entry);
        return switch (entry) {
            case FPS -> Status.ALWAYS_ON;
            case TPS, MEMORY -> Status.IN_OVERLAY;
            default -> Status.NEVER;
        };
    }

    /** Entries registered by other mods start as shown with F3, and hidden in the performance profile. */
    private static Status otherStatus(Profile chosen) {
        return chosen == Profile.PERFORMANCE ? Status.NEVER : Status.IN_OVERLAY;
    }

    private Profile matchingProfile() {
        for (Profile candidate : Profile.values()) {
            boolean matches = true;
            for (EntryId entry : EntryId.values()) matches &= saved(entry.id) == profileStatus(entry, candidate);
            for (DebugScreenApi.Registered mod : DebugScreenApi.entries()) {
                matches &= saved(mod.id()) == otherStatus(candidate);
            }
            if (matches) return candidate;
        }
        return null;
    }

    public Profile profile() {
        return profile;
    }

    public void load(Profile chosen) {
        overrides.clear();
        apply(chosen);
        save();
    }

    public Status status(String id) {
        Status status = overrides.get(id);
        return status != null ? status : saved(id);
    }

    private Status saved(String id) {
        Status status = statuses.get(id);
        return status != null ? status : otherStatus(profile);
    }

    public void set(String id, Status status) {
        overrides.remove(id);
        if (saved(id) == status) return;
        // keep what other mods' entries show now, whichever profile they took it from
        for (DebugScreenApi.Registered mod : DebugScreenApi.entries()) statuses.put(mod.id(), saved(mod.id()));
        statuses.put(id, status);
        profile = matchingProfile();
        save();
    }

    /** Changes an entry until the game closes; nothing is saved. */
    public void override(String id, Status status) {
        overrides.put(id, status);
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
