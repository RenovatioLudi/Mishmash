package gtnhqol.mishmash.client;

import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.logic.HistoryFiles;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.world.level.storage.LevelResource;

/**
 * Sent chat and commands, one history per singleplayer world and per server. The chat's own list is filled from the
 * place's file the first time it is used there, and written back after every message.
 */
public final class ChatHistory {

    /** Longer lines are not loaded: this is what the chat box lets a player send. */
    private static final int MAX_MESSAGE_LENGTH = 256;

    /** The file the chat's list currently holds, or null. */
    private static Path loaded;
    /** False when that file could not be read, so that it is not written over. */
    private static boolean writable;

    private ChatHistory() {
    }

    /** Makes {@code recent} the history of the current world or server. */
    public static void sync(List<String> recent) {
        if (!Mishmash.settings.persistCommandHistory) {
            // what is typed while this is off must not reach the file if it is turned on again
            loaded = null;
            return;
        }
        Path file = currentFile();
        if (file == null || file.equals(loaded)) return;
        loaded = file;
        writable = false;
        recent.clear();
        try {
            recent.addAll(HistoryFiles.load(file, Mishmash.settings.commandHistoryLength, MAX_MESSAGE_LENGTH));
            writable = true;
        } catch (IOException e) {
            Mishmash.LOGGER.warn("Could not load the command history file {}", file, e);
        }
    }

    public static void save(List<String> recent) {
        if (!Mishmash.settings.persistCommandHistory) return;
        Path file = currentFile();
        if (file == null || !file.equals(loaded) || !writable) return;
        try {
            HistoryFiles.save(file, recent, Mishmash.settings.commandHistoryLength);
        } catch (IOException e) {
            Mishmash.LOGGER.warn("Could not save the command history file {}", file, e);
        }
    }

    /** The chat was cleared on leaving; load again next time, even in the same place. */
    public static void forget() {
        loaded = null;
    }

    /** A world was deleted: its history goes with it. */
    public static void deleteWorld(String folderName) {
        if (!Mishmash.settings.persistCommandHistory) return;
        Path file = HistoryFiles.file(folder("local"), folderName);
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            Mishmash.LOGGER.warn("Could not delete the command history file {}", file, e);
        }
        if (file.equals(loaded)) loaded = null;
    }

    private static Path currentFile() {
        Minecraft minecraft = Minecraft.getInstance();
        IntegratedServer server = minecraft.getSingleplayerServer();
        if (server != null) {
            Path world = server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
            return HistoryFiles.file(folder("local"), world.getFileName().toString());
        }
        ServerData data = minecraft.getCurrentServer();
        if (data == null) return null;
        String name = HistoryFiles.serverName(data.name, data.ip, I18n.get("selectServer.defaultName"));
        return HistoryFiles.file(folder("server"), name);
    }

    private static Path folder(String kind) {
        return Minecraft.getInstance().gameDirectory.toPath()
                .resolve("localdata").resolve("command_history").resolve(kind);
    }
}
