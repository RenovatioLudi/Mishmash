package gtnhqol.mishmash.tabfaces;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;

/**
 * Which face texture belongs to which player, filled by lookups that answer later. A lookup that gave nothing is tried
 * again after the retry delay, the next time the face is asked for, but never while the last one still runs. A player
 * nobody asked about for 30 seconds is forgotten (TabFaces' serverGuiTTL).
 */
public final class FaceCache<K, T> {
    static final long FORGET_MILLIS = 30_000;

    /** Starts a lookup. It calls {@code fetched} when it is over, and {@code found} if and when there is a face. */
    public interface Lookup<K, T> {
        void start(K key, Consumer<T> found, Runnable fetched);
    }

    private static final class Entry<T> {
        volatile T face;
        volatile boolean running;
        long lastAsked;
        long lastAttempt;
        boolean attempted;
    }

    private final Map<K, Entry<T>> entries = new HashMap<>();
    private final LongSupplier clock;
    private final IntSupplier retrySeconds;

    public FaceCache(LongSupplier clock, IntSupplier retrySeconds) {
        this.clock = clock;
        this.retrySeconds = retrySeconds;
    }

    /** The face for a player, or null while there is none. */
    public T get(K key, Lookup<K, T> lookup) {
        long now = clock.getAsLong();
        entries.values().removeIf(e -> now - e.lastAsked > FORGET_MILLIS);
        Entry<T> entry = entries.computeIfAbsent(key, k -> new Entry<>());
        entry.lastAsked = now;
        if (entry.face == null && !entry.running
                && (!entry.attempted || now - entry.lastAttempt >= retrySeconds.getAsInt() * 1000L)) {
            entry.attempted = true;
            entry.running = true;
            entry.lastAttempt = now;
            lookup.start(key, face -> entry.face = face, () -> entry.running = false);
        }
        return entry.face;
    }
}
