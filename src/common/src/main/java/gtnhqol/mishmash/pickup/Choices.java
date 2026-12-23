package gtnhqol.mishmash.pickup;

import gtnhqol.mishmash.Mishmash;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.ReentrantLock;

/**
 * What each player has asked for, in {@code config/mishmash_pickup_players.properties}. Written off the server
 * thread when something changes, through a temporary file and a rename, so a write that dies leaves the old file.
 */
public final class Choices {

    public static final String FILE_NAME = "mishmash_pickup_players.properties";

    /** SERVER is a choice of its own: it keeps a later login preference from filling the gap. */
    public enum Choice {
        ON, OFF, SERVER;

        String token() {
            return this == ON ? "true" : this == OFF ? "false" : "server";
        }

        static Choice parse(String key, String text) {
            if ("server".equalsIgnoreCase(text)) return SERVER;
            if ("true".equalsIgnoreCase(text)) return ON;
            if (!"false".equalsIgnoreCase(text)) {
                Mishmash.LOGGER.warn("Unrecognised choice {} for {}, reading as off", text, key);
            }
            return OFF;
        }
    }

    private final Map<UUID, Choice> map = new ConcurrentHashMap<>();
    private final ReentrantLock writing = new ReentrantLock();
    private final AtomicBoolean dirty = new AtomicBoolean();
    private final AtomicBoolean queued = new AtomicBoolean();
    private Path file;
    private ExecutorService writer;

    public void load(Path configDir) {
        file = configDir.resolve(FILE_NAME);
        map.clear();
        dirty.set(false);
        if (!Files.isRegularFile(file)) return;
        Properties p = new Properties();
        // A malformed escape throws IllegalArgumentException; one bad line must not stop the game.
        try (InputStream in = Files.newInputStream(file)) {
            p.load(in);
        } catch (IOException | IllegalArgumentException e) {
            Mishmash.LOGGER.error("Could not read {}", file, e);
            return;
        }
        for (String key : p.stringPropertyNames()) {
            try {
                map.put(UUID.fromString(key), Choice.parse(key, p.getProperty(key)));
            } catch (IllegalArgumentException bad) {
                // not a UUID: drop the line rather than the file
            }
        }
    }

    /** null: the player has never chosen. */
    public Choice get(UUID id) {
        return map.get(id);
    }

    public void set(UUID id, Choice value) {
        if (map.put(id, value) == value) return;
        dirty.set(true);
        if (queued.compareAndSet(false, true)) writer().execute(() -> {
            queued.set(false);
            write();
        });
    }

    /**
     * Writes anything not yet on disk, on the calling thread. Called as the server stops, so it waits only so long for
     * a write already under way: a hung disk must not hang the server.
     */
    public void flush() {
        try {
            if (!writing.tryLock(5, TimeUnit.SECONDS)) {
                Mishmash.LOGGER.error("Still writing {} after 5 s; not waiting any longer", file);
                return;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }
        try {
            write();
        } finally {
            writing.unlock();
        }
    }

    private synchronized ExecutorService writer() {
        if (writer == null) {
            writer = Executors.newSingleThreadExecutor(task -> {
                Thread thread = new Thread(task, "Mishmash pickup preference writer");
                thread.setDaemon(true);
                return thread;
            });
        }
        return writer;
    }

    private void write() {
        writing.lock();
        try {
            if (file == null || !dirty.getAndSet(false)) return;
            Properties p = new Properties();
            for (Map.Entry<UUID, Choice> e : map.entrySet()) {
                p.setProperty(e.getKey().toString(), e.getValue().token());
            }
            Path temporary = file.resolveSibling(file.getFileName() + ".new");
            try {
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                p.store(bytes, "Per-player choices for pickup into inventory, by player UUID. true = on, false = off,"
                        + " server = follow the server default.");
                Files.createDirectories(file.toAbsolutePath().getParent());
                try (FileChannel out = FileChannel.open(temporary, StandardOpenOption.CREATE,
                        StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING)) {
                    ByteBuffer data = ByteBuffer.wrap(bytes.toByteArray());
                    while (data.hasRemaining()) out.write(data);
                    out.force(true);
                }
                replace(temporary, file);
            } catch (IOException e) {
                // still to be written: the next change, or the server stopping, tries again
                dirty.set(true);
                Mishmash.LOGGER.error("Could not write {}", file, e);
            }
        } finally {
            writing.unlock();
        }
    }

    /** On Windows a virus scanner can hold the target for a moment, so the rename is retried. */
    private static void replace(Path from, Path to) throws IOException {
        IOException last = null;
        for (int attempt = 0; attempt < 3; attempt++) {
            if (attempt > 0) {
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            try {
                Files.move(from, to, StandardCopyOption.ATOMIC_MOVE);
                return;
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(from, to, StandardCopyOption.REPLACE_EXISTING);
                return;
            } catch (IOException e) {
                last = e;
            }
        }
        throw last;
    }
}
