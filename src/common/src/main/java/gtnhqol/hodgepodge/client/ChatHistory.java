package gtnhqol.hodgepodge.client;

import gtnhqol.hodgepodge.Hodgepodge;
import gtnhqol.hodgepodge.logic.HistoryFiles;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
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

    private ChatHistory() {
    }

    /** Makes {@code recent} the history of the current world or server. */
    public static void sync(List<String> recent) {
        if (!Hodgepodge.settings.persistCommandHistory) return;
        Path file = currentFile();
        if (file == null || file.equals(loaded)) return;
        loaded = file;
        recent.clear();
        try {
            recent.addAll(HistoryFiles.load(file, Hodgepodge.settings.commandHistoryLength, MAX_MESSAGE_LENGTH));
        } catch (IOException e) {
            Hodgepodge.LOGGER.warn("Could not load the command history file {}", file, e);
        }
    }

    public static void save(List<String> recent) {
        if (!Hodgepodge.settings.persistCommandHistory) return;
        Path file = currentFile();
        if (file == null || !file.equals(loaded)) return;
        try {
            HistoryFiles.save(file, recent, Hodgepodge.settings.commandHistoryLength);
        } catch (IOException e) {
            Hodgepodge.LOGGER.warn("Could not save the command history file {}", file, e);
        }
    }

    /** The chat was cleared on leaving; load again next time, even in the same place. */
    public static void forget() {
        loaded = null;
    }

    /** A world was deleted: its history goes with it. */
    public static void deleteWorld(String folderName) {
        if (!Hodgepodge.settings.persistCommandHistory) return;
        Path file = folder("local").resolve(HistoryFiles.fileName(folderName));
        try {
                Files.deleteIfExists(file);
        } catch (IOException e) {
            Hodgepodge.LOGGER.warn("Could not delete the command history file {}", file, e);
        }
        if (file.equals(loaded)) loaded = null;
    }

    private static Path currentFile() {
        Minecraft minecraft = Minecraft.getInstance();
        IntegratedServer server = minecraft.getSingleplayerServer();
        if (server != null) {
            Path world = server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
            return folder("local").resolve(HistoryFiles.fileName(world.getFileName().toString()));
        }
        ServerData data = minecraft.getCurrentServer();
        if (data != null) return folder("server").resolve(HistoryFiles.fileName(data.name));
        return null;
    }

    private static Path folder(String kind) {
        return Minecraft.getInstance().gameDirectory.toPath()
                .resolve("localdata").resolve("command_history").resolve(kind);
    }
}
