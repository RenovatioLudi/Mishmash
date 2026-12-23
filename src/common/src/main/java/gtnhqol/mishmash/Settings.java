package gtnhqol.mishmash;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.function.Consumer;
import java.util.regex.Pattern;

/**
 * The settings in config/mishmash.properties. Where Hodgepodge has the setting, the name is Hodgepodge's and the default
 * is what a GT New Horizons player sees. The file is read once at start; a value that can't be read falls back to its
 * default.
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
    /** GT New Horizons' own name for it (its core mod, not Hodgepodge). */
    public boolean showConfirmExitWindow = true;
    public boolean replyCommand = true;
    /** The player's own choice; on the hosting machine also the default for players who haven't chosen. */
    public boolean pickupIntoInventory = true;
    public boolean allowHotbarWhenInventoryFull = true;
    public boolean allowPlayerOverride = true;
    public boolean resyncAfterPickup = true;
    /** TabFaces' name for it, as is its default. */
    public boolean enableFacesInServerMenu = true;
    public int faceRetrySeconds = 60;
    /** The use keys' settings, with the defaults Zyin's HUD had. */
    public boolean eatingAid = true;
    public boolean potionAid = true;
    public boolean enderPearlAid = true;
    public boolean torchAid = true;
    public boolean basicEating = false;
    public boolean eatGoldenFood = false;
    public boolean eatRawFood = false;
    public boolean prioritizeFoodInHotbar = false;
    public boolean usePvpSoup = false;
    public boolean torchAidKeepsToolActions = true;
    // from GT New Horizons' Angelica
    public boolean styledText = true;
    public boolean textAmpersandCodes = true;
    public boolean textRgbColors = true;
    public boolean textGradients = true;
    public boolean textRainbow = true;
    public boolean textWave = true;
    public boolean textUpsideDown = true;
    public boolean textShadow = true;
    public double textWaveAmplitude = 2;
    public boolean f3Screen = true;
    public int f3Scale = -1;
    public boolean menuBlur = false;
    public int menuBlurRadius = 12;
    public int menuBlurFadeTime = 200;
    public String menuBlurExcludedScreens = "net.minecraft.client.gui.screens.ChatScreen,"
            + "net.minecraft.client.gui.screens.InBedChatScreen";
    public String menuBlurGradientTopColor = "75000000";
    public String menuBlurGradientBottomColor = "75000000";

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
        showConfirmExitWindow = bool(p, "showConfirmExitWindow", showConfirmExitWindow);
        replyCommand = bool(p, "replyCommand", replyCommand);
        pickupIntoInventory = bool(p, "pickupIntoInventory", pickupIntoInventory);
        allowHotbarWhenInventoryFull = bool(p, "allowHotbarWhenInventoryFull", allowHotbarWhenInventoryFull);
        allowPlayerOverride = bool(p, "allowPlayerOverride", allowPlayerOverride);
        resyncAfterPickup = bool(p, "resyncAfterPickup", resyncAfterPickup);
        enableFacesInServerMenu = bool(p, "enableFacesInServerMenu", enableFacesInServerMenu);
        faceRetrySeconds = number(p, "faceRetrySeconds", faceRetrySeconds, 10, 99999);
        eatingAid = bool(p, "eatingAid", eatingAid);
        potionAid = bool(p, "potionAid", potionAid);
        enderPearlAid = bool(p, "enderPearlAid", enderPearlAid);
        torchAid = bool(p, "torchAid", torchAid);
        basicEating = bool(p, "basicEating", basicEating);
        eatGoldenFood = bool(p, "eatGoldenFood", eatGoldenFood);
        eatRawFood = bool(p, "eatRawFood", eatRawFood);
        prioritizeFoodInHotbar = bool(p, "prioritizeFoodInHotbar", prioritizeFoodInHotbar);
        usePvpSoup = bool(p, "usePvpSoup", usePvpSoup);
        torchAidKeepsToolActions = bool(p, "torchAidKeepsToolActions", torchAidKeepsToolActions);
        styledText = bool(p, "styledText", styledText);
        textAmpersandCodes = bool(p, "textAmpersandCodes", textAmpersandCodes);
        textRgbColors = bool(p, "textRgbColors", textRgbColors);
        textGradients = bool(p, "textGradients", textGradients);
        textRainbow = bool(p, "textRainbow", textRainbow);
        textWave = bool(p, "textWave", textWave);
        textUpsideDown = bool(p, "textUpsideDown", textUpsideDown);
        textShadow = bool(p, "textShadow", textShadow);
        textWaveAmplitude = decimal(p, "textWaveAmplitude", textWaveAmplitude, 1, 8);
        f3Screen = bool(p, "f3Screen", f3Screen);
        f3Scale = number(p, "f3Scale", f3Scale, -1, 16);
        menuBlur = bool(p, "menuBlur", menuBlur);
        menuBlurRadius = number(p, "menuBlurRadius", menuBlurRadius, 1, 100);
        menuBlurFadeTime = number(p, "menuBlurFadeTime", menuBlurFadeTime, 0, 2000);
        menuBlurExcludedScreens = p.getProperty("menuBlurExcludedScreens", menuBlurExcludedScreens).trim();
        menuBlurGradientTopColor = p.getProperty("menuBlurGradientTopColor", menuBlurGradientTopColor).trim();
        menuBlurGradientBottomColor = p.getProperty("menuBlurGradientBottomColor", menuBlurGradientBottomColor).trim();
    }

    private static boolean bool(Properties p, String key, boolean fallback) {
        String value = p.getProperty(key);
        if (value == null) return fallback;
        value = value.trim();
        if (value.equalsIgnoreCase("true")) return true;
        if (value.equalsIgnoreCase("false")) return false;
        return fallback;
    }

    private static double decimal(Properties p, String key, double fallback, double min, double max) {
        String value = p.getProperty(key);
        if (value == null) return fallback;
        try {
            double number = Double.parseDouble(value.trim());
            return Double.isNaN(number) ? fallback : Math.max(min, Math.min(max, number));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static int number(Properties p, String key, int fallback, int min, int max) {
        String value = p.getProperty(key);
        if (value == null) return fallback;
        try {
            return (int) Math.max(min, Math.min(max, Long.parseLong(value.trim())));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public void setFastBlockPlacing(boolean on) {
        fastBlockPlacing = on;
        save(Map.of("fastBlockPlacing", String.valueOf(on)));
    }

    public void setShowConfirmExitWindow(boolean on) {
        showConfirmExitWindow = on;
        save(Map.of("showConfirmExitWindow", String.valueOf(on)));
    }

    public void setF3Scale(int scale) {
        f3Scale = scale;
        save(Map.of("f3Scale", String.valueOf(scale)));
    }

    /** Every setting as text, in the file's order. */
    public Map<String, String> values() {
        Map<String, String> values = new LinkedHashMap<>();
        for (String line : describe()) {
            if (line.isEmpty() || line.startsWith("#")) continue;
            int equals = line.indexOf('=');
            values.put(line.substring(0, equals), line.substring(equals + 1));
        }
        return values;
    }

    /**
     * Takes new text for some settings and writes the ones that changed to the file. A number out of range is brought
     * into it, and text that can't be read changes nothing.
     */
    public void change(Map<String, String> changes) {
        Map<String, String> before = values();
        Properties p = new Properties();
        p.putAll(changes);
        apply(p);
        Map<String, String> changed = values();
        changed.entrySet().removeIf(entry -> entry.getValue().equals(before.get(entry.getKey())));
        if (!changed.isEmpty()) save(changed);
    }

    /** Writes some settings back, leaving the rest of the file as the player had it. */
    private void save(Map<String, String> changed) {
        if (file == null) return;
        try {
            List<String> lines = new ArrayList<>();
            if (Files.exists(file)) {
                new String(Files.readAllBytes(file), StandardCharsets.UTF_8).lines().forEach(lines::add);
            } else {
                lines = describe();
            }
            for (Map.Entry<String, String> setting : changed.entrySet()) {
                String key = setting.getKey();
                Pattern line = Pattern.compile("^\\s*" + key + "(\\s*[=:].*|\\s+.*|\\s*)$");
                boolean found = false;
                for (int i = 0; i < lines.size(); i++) {
                    if (line.matcher(lines.get(i)).matches()) {
                        lines.set(i, key + "=" + setting.getValue());
                        found = true;
                    }
                }
                if (!found) lines.add(key + "=" + setting.getValue());
            }
            write(file, lines);
        } catch (IOException e) {
            warn.accept("Could not save " + file + ": " + e);
        }
    }

    private List<String> describe() {
        return new ArrayList<>(List.of(
                "# Mishmash. Read when the game starts.",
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
                "# Change the wait between music tracks (menu, credits and dragon music are not affected). On 26.x it applies",
                "# only while Music Frequency is \"Default\".",
                "configurableMusicDelay=" + configurableMusicDelay,
                "# Shortest and longest wait in seconds (0-3600).",
                "musicDelayMinSeconds=" + musicDelayMinSeconds,
                "musicDelayMaxSeconds=" + musicDelayMaxSeconds,
                "",
                "# Open to LAN uses this port when it is free.",
                "enableDefaultLanPort=" + enableDefaultLanPort,
                "# 0-65535, 0 for a random port as in vanilla.",
                "defaultLanPort=" + defaultLanPort,
                "",
                "# Ask before the game closes. \"Don't Show Again!\" sets this to false. Turn it off if another mod",
                "# already asks.",
                "showConfirmExitWindow=" + showConfirmExitWindow,
                "",
                "# /r <message> replies to the last player who whispered to you, where nothing else provides /r.",
                "replyCommand=" + replyCommand,
                "",
                "# Picked-up items fill the main inventory before empty hotbar slots. The server does this, so it needs",
                "# Mishmash too. Your own choice; players can also use /pickupinv. In a world you host, it is also the",
                "# default for players who haven't chosen.",
                "pickupIntoInventory=" + pickupIntoInventory,
                "# The next three are read by the server when it starts.",
                "# With the main inventory full, items picked up off the ground may still go to the hotbar.",
                "allowHotbarWhenInventoryFull=" + allowHotbarWhenInventoryFull,
                "# Players may choose for themselves; false puts pickupIntoInventory above on everyone.",
                "allowPlayerOverride=" + allowPlayerOverride,
                "# Correct a hotbar slot that a player's game may have filled by itself.",
                "resyncAfterPickup=" + resyncAfterPickup,
                "",
                "# Players' faces in the list that appears over a server's player count in the multiplayer screen.",
                "enableFacesInServerMenu=" + enableFacesInServerMenu,
                "# Seconds before a face that could not be fetched is tried again (10-99999).",
                "faceRetrySeconds=" + faceRetrySeconds,
                "",
                "# One key each to eat, to drink a potion and to throw an ender pearl from anywhere in the inventory.",
                "eatingAid=" + eatingAid,
                "potionAid=" + potionAid,
                "enderPearlAid=" + enderPearlAid,
                "# Right click with a pickaxe, axe, shovel or empty hand places a torch. Also covers the Place Torch key.",
                "torchAid=" + torchAid,
                "# Eating: false picks the food that wastes the least hunger, true the one with the highest saturation per",
                "# hunger point.",
                "basicEating=" + basicEating,
                "# Golden apples and golden carrots.",
                "eatGoldenFood=" + eatGoldenFood,
                "# Raw meat and raw fish.",
                "eatRawFood=" + eatRawFood,
                "# Use food on the hotbar before looking in the main inventory.",
                "prioritizeFoodInHotbar=" + prioritizeFoodInHotbar,
                "# For servers with a PvP Soup or Fast Soup plugin: mushroom stew is used at once and before other food.",
                "usePvpSoup=" + usePvpSoup,
                "# An axe still strips logs and a shovel still makes paths; Torch Aid only acts where the tool would not.",
                "# false: Torch Aid places a torch there too.",
                "torchAidKeepsToolActions=" + torchAidKeepsToolActions,
                "",
                "# Colour and effect codes as players type them in GT New Horizons: &0-&f, &k-&o, &r, &#RRGGBB,",
                "# &g&#RRGGBB&#RRGGBB (gradient), &q (rainbow), &z (wave), &v (upside down), &u or &u&#RRGGBB (shadow).",
                "# \\& is a plain &.",
                "styledText=" + styledText,
                "# Read & codes; off leaves only the codes written with a section sign.",
                "textAmpersandCodes=" + textAmpersandCodes,
                "textRgbColors=" + textRgbColors,
                "textGradients=" + textGradients,
                "textRainbow=" + textRainbow,
                "textWave=" + textWave,
                "textUpsideDown=" + textUpsideDown,
                "textShadow=" + textShadow,
                "# How far waving text moves (1-8).",
                "textWaveAmplitude=" + textWaveAmplitude,
                "",
                "# The F3 screen as titled panels, where the game doesn't have them already (before 26.4).",
                "f3Screen=" + f3Screen,
                "# Size of the F3 text: -1 as your GUI scale, 0 half the largest that fits, 1-16 that size. Never",
                "# larger than your GUI scale. From 26.3 the game has its own setting, which applies instead.",
                "f3Scale=" + f3Scale,
                "",
                "# Blur the world behind open menus (1.20.1 only; the game does this itself from 1.21).",
                "menuBlur=" + menuBlur,
                "# Strength in pixels (1-100) and fade-in time in milliseconds (0-2000).",
                "menuBlurRadius=" + menuBlurRadius,
                "menuBlurFadeTime=" + menuBlurFadeTime,
                "# Screen classes that are never blurred, separated by commas.",
                "menuBlurExcludedScreens=" + menuBlurExcludedScreens,
                "# The background gradient while blurring, as AARRGGBB.",
                "menuBlurGradientTopColor=" + menuBlurGradientTopColor,
                "menuBlurGradientBottomColor=" + menuBlurGradientBottomColor));
    }

    private static void write(Path file, List<String> lines) throws IOException {
        Path folder = file.toAbsolutePath().getParent();
        Files.createDirectories(folder);
        Path temporary = Files.createTempFile(folder, "mishmash", ".tmp");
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
