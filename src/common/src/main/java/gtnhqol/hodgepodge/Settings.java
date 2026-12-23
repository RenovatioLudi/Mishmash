package gtnhqol.hodgepodge;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.function.Consumer;
import java.util.regex.Pattern;

/**
 * The settings in config/hodgepodge.properties. The names are Hodgepodge's and the defaults are what a GT New Horizons
 * player sees. The file is read once at start; a value that can't be read falls back to its default.
 */
public final class Settings {

    public boolean persistCommandHistory = true;
    public int commandHistoryLength = 50;
    public boolean longerChat = true;
    public int chatLength = 8191;
    public boolean transparentChat = true;
    public boolean reloadSoundsButton = true;
    public boolean logarithmicVolumeControl = true;
    public boolean hideCrosshairInGui = true;
    public boolean f1ShowHand = false;
    public boolean fastBlockPlacing = false;
    public boolean hidePotionParticlesFromSelf = true;
    public boolean configurableMusicDelay = true;
    public int musicDelayMinSeconds = 5;
    public int musicDelayMaxSeconds = 300;
    public boolean enableDefaultLanPort = true;
    public int defaultLanPort = 25565;

    private static final Pattern FAST_PLACING_LINE = Pattern.compile("^\\s*fastBlockPlacing(\\s*[=:].*|\\s+.*|\\s*)$");

    private final Path file;
    private final Consumer<String> warn;

    /** Defaults only, not tied to a file. */
    public Settings() {
        this(null, message -> { });
    }

    private Settings(Path file, Consumer<String> warn) {
        this.file = file;
        this.warn = warn;
    }

    /** Reads {@code file}, or writes it with the defaults when it doesn't exist. */
    public static Settings load(Path file, Consumer<String> warn) {
        Settings s = new Settings(file, warn);
        try {
            if (Files.exists(file)) {
                Properties p = new Properties();
                // decoded leniently: one bad byte should not throw away every setting
                p.load(new StringReader(new String(Files.readAllBytes(file), StandardCharsets.UTF_8)));
                s.apply(p);
            } else {
                write(file, s.describe());
            }
        } catch (IOException | IllegalArgumentException e) {
            warn.accept("Could not read " + file + ", using the defaults: " + e);
        }
        return s;
    }

    private void apply(Properties p) {
        persistCommandHistory = bool(p, "persistCommandHistory", persistCommandHistory);
        commandHistoryLength = number(p, "commandHistoryLength", commandHistoryLength, 1, 32767);
        longerChat = bool(p, "longerChat", longerChat);
        chatLength = number(p, "chatLength", chatLength, 100, 32767);
        transparentChat = bool(p, "transparentChat", transparentChat);
        reloadSoundsButton = bool(p, "reloadSoundsButton", reloadSoundsButton);
        logarithmicVolumeControl = bool(p, "logarithmicVolumeControl", logarithmicVolumeControl);
        hideCrosshairInGui = bool(p, "hideCrosshairInGui", hideCrosshairInGui);
        f1ShowHand = bool(p, "f1ShowHand", f1ShowHand);
        fastBlockPlacing = bool(p, "fastBlockPlacing", fastBlockPlacing);
        hidePotionParticlesFromSelf = bool(p, "hidePotionParticlesFromSelf", hidePotionParticlesFromSelf);
        configurableMusicDelay = bool(p, "configurableMusicDelay", configurableMusicDelay);
        musicDelayMinSeconds = number(p, "musicDelayMinSeconds", musicDelayMinSeconds, 0, 3600);
        musicDelayMaxSeconds = number(p, "musicDelayMaxSeconds", musicDelayMaxSeconds, 0, 3600);
        enableDefaultLanPort = bool(p, "enableDefaultLanPort", enableDefaultLanPort);
        defaultLanPort = number(p, "defaultLanPort", defaultLanPort, 0, 65535);
    }

    private static boolean bool(Properties p, String key, boolean fallback) {
        String value = p.getProperty(key);
        if (value == null) return fallback;
        value = value.trim();
        if (value.equalsIgnoreCase("true")) return true;
        if (value.equalsIgnoreCase("false")) return false;
        return fallback;
    }

    private static int number(Properties p, String key, int fallback, int min, int max) {
        String value = p.getProperty(key);
        if (value == null) return fallback;
        try {
            return Math.max(min, Math.min(max, Integer.parseInt(value.trim())));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    /** Changes the fast block placing toggle and writes it back, leaving the rest of the file as the player had it. */
    public void setFastBlockPlacing(boolean on) {
        fastBlockPlacing = on;
        if (file == null) return;
        try {
            List<String> lines = new ArrayList<>();
            if (Files.exists(file)) {
                new String(Files.readAllBytes(file), StandardCharsets.UTF_8).lines().forEach(lines::add);
            } else {
                lines = describe();
            }
            boolean found = false;
            for (int i = 0; i < lines.size(); i++) {
                if (FAST_PLACING_LINE.matcher(lines.get(i)).matches()) {
                    lines.set(i, "fastBlockPlacing=" + on);
                    found = true;
                }
            }
            if (!found) lines.add("fastBlockPlacing=" + on);
            write(file, lines);
        } catch (IOException e) {
            warn.accept("Could not save " + file + ": " + e);
        }
    }

    private List<String> describe() {
        return new ArrayList<>(List.of(
                "# Hodgepodge Modern. Read when the game starts.",
                "",
                "# Keep sent chat and commands for each world and server across restarts.",
                "persistCommandHistory=" + persistCommandHistory,
                "# How many of them to keep (1-32767).",
                "commandHistoryLength=" + commandHistoryLength,
                "",
                "# Keep more than 100 lines of chat.",
                "longerChat=" + longerChat,
                "# How many lines (100-32767).",
                "chatLength=" + chatLength,
                "",
                "# No dark box behind chat lines while chat is closed.",
                "transparentChat=" + transparentChat,
                "",
                "# A Refresh Sounds button under Music & Sounds.",
                "reloadSoundsButton=" + reloadSoundsButton,
                "",
                "# The Master Volume slider on a squared curve, so it works over its whole length. Turn off if another",
                "# mod already curves the volume.",
                "logarithmicVolumeControl=" + logarithmicVolumeControl,
                "",
                "# No crosshair while a screen other than chat is open.",
                "hideCrosshairInGui=" + hideCrosshairInGui,
                "",
                "# F1 cycles: all shown, HUD hidden with the held item, HUD and item hidden.",
                "f1ShowHand=" + f1ShowHand,
                "",
                "# Fast block placing, on or off. The key under Controls changes this.",
                "fastBlockPlacing=" + fastBlockPlacing,
                "",
                "# No particles from your own potion effects.",
                "hidePotionParticlesFromSelf=" + hidePotionParticlesFromSelf,
                "",
                "# Change the wait between music tracks (menu, credits and dragon music are not affected).",
                "configurableMusicDelay=" + configurableMusicDelay,
                "# Shortest and longest wait in seconds (0-3600).",
                "musicDelayMinSeconds=" + musicDelayMinSeconds,
                "musicDelayMaxSeconds=" + musicDelayMaxSeconds,
                "",
                "# Open to LAN uses this port when it is free.",
                "enableDefaultLanPort=" + enableDefaultLanPort,
                "# 0-65535, 0 for a random port as in vanilla.",
                "defaultLanPort=" + defaultLanPort));
    }

    private static void write(Path file, List<String> lines) throws IOException {
        Path folder = file.toAbsolutePath().getParent();
        Files.createDirectories(folder);
        Path temporary = Files.createTempFile(folder, "hodgepodge", ".tmp");
        try {
            Files.write(temporary, String.join("\n", lines).concat("\n").getBytes(StandardCharsets.UTF_8));
            try {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
