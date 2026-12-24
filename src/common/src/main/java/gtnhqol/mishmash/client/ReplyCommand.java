package gtnhqol.mishmash.client;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.tree.CommandNode;
import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.logic.ReplyLine;
//#if >=26.4
import gtnhqol.mishmash.mixin.CommandBoxAccessor;
//#endif
import java.lang.ref.WeakReference;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

/** "/r message" sends "/msg name message" to the last player who whispered to you on this connection. */
public final class ReplyCommand {

    /** The translation key of vanilla's "X whispers to you". */
    private static final String INCOMING = "commands.message.display.incoming";

    private static String sender;
    private static WeakReference<ClientPacketListener> heardOn = new WeakReference<>(null);
    /** The "r" this added to the command list, so that the chat box does not mark it as unknown. */
    private static CommandNode<?> ownNode;
    /** The last command list a server sent. */
    private static WeakReference<CommandDispatcher<?>> received = new WeakReference<>(null);

    private ReplyCommand() {
    }

    /** A player chat message that was shown. */
    public static void heard(ChatType.Bound bound, GameProfile from) {
        if (!isWhisper(bound)) return;
        //#if <=1.21.1
        remember(from.getName());
        //#else
        remember(from.name());
        //#endif
    }

    /** A server that sends chat without signatures passes a whisper on as a system message. */
    public static void heardSystem(Component message) {
        if (message.getContents() instanceof TranslatableContents contents && INCOMING.equals(contents.getKey())
                && contents.getArgs().length > 0 && contents.getArgs()[0] instanceof Component from) {
            attribute(from);
        }
    }

    /** A whisper with a sender's name and no signature: from the console, a command block or a plugin. */
    public static void heardDisguised(ChatType.Bound bound) {
        if (isWhisper(bound)) attribute(bound.name());
    }

    private static boolean isWhisper(ChatType.Bound bound) {
        //#if <=1.20.1
        return INCOMING.equals(bound.chatType().chat().translationKey());
        //#else
        return INCOMING.equals(bound.chatType().value().chat().translationKey());
        //#endif
    }

    /**
     * Finds the online player a whisper's name belongs to. When there is none, or the player is blocked, nobody is
     * left to reply to: going on with an earlier whisperer would send the reply to the wrong person.
     */
    private static void attribute(Component from) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection == null) return;
        // the display name may carry a team prefix; its insertion is the bare name, and beats a look-alike nickname
        PlayerInfo found = online(connection, from.getStyle().getInsertion());
        if (found == null) found = online(connection, from.getString());
        if (found == null) {
            forget();
            return;
        }
        //#if <=1.21.1
        String name = found.getProfile().getName();
        boolean blocked = Minecraft.getInstance().isBlocked(found.getProfile().getId());
        //#else
        String name = found.getProfile().name();
        boolean blocked = Minecraft.getInstance().isBlocked(found.getProfile().id());
        //#endif
        if (blocked) forget();
        else remember(name);
    }

    private static PlayerInfo online(ClientPacketListener connection, String name) {
        for (PlayerInfo player : connection.getOnlinePlayers()) {
            //#if <=1.21.1
            if (player.getProfile().getName().equals(name)) return player;
            //#else
            if (player.getProfile().name().equals(name)) return player;
            //#endif
        }
        return null;
    }

    private static void forget() {
        heardOn = new WeakReference<>(null);
    }

    private static void remember(String name) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection == null || name.isEmpty()) return;
        sender = name;
        heardOn = new WeakReference<>(connection);
    }

    /** Handles a typed command if it is this mod's "/r". False leaves it to the game. */
    public static boolean run(ClientPacketListener connection, String command) {
        String text = ReplyLine.text(command);
        if (text == null || !Mishmash.settings.replyCommand) return false;
        CommandDispatcher<?> commands = commandList(connection);
        // without a list from the server there is no telling whether it has its own /r, so the command goes to it
        if (commands == null || received.get() != commands) return false;
        CommandNode<?> node = commands.getRoot().getChild("r");
        // the server, or another mod, has its own /r
        if (node != null && node != ownNode) return false;
        if (heardOn.get() != connection) {
            say(Component.translatable("mishmash.reply.none"));
        } else if (text.isEmpty()) {
            say(Component.translatable("mishmash.reply.usage", sender));
        } else {
            String whisper = "msg " + sender + " " + text;
            //#if <=1.20.1
            // 1.20.1 drops the connection on a longer command, and the added name can make it one
            if (whisper.length() > 256) {
                say(Component.translatable("mishmash.reply.long"));
                return true;
            }
            //#endif
            connection.sendCommand(whisper);
        }
        return true;
    }

    /** The commands the server sent, with any that other mods added on this side. Null if they cannot be read. */
    public static CommandDispatcher<?> commandList(ClientPacketListener connection) {
        //#if <=26.3
        return connection.getCommands();
        //#else
        Object box = connection.commandSuggestions();
        return box instanceof CommandBoxAccessor accessor ? accessor.mishmash$dispatcher() : null;
        //#endif
    }

    /** Adds "r" to a freshly received command list, unless it has one. */
    public static <S> void addNode(CommandDispatcher<S> commands) {
        received = new WeakReference<>(commands);
        if (!Mishmash.settings.replyCommand || commands.getRoot().getChild("r") != null) return;
        commands.register(LiteralArgumentBuilder.<S>literal("r")
                .then(RequiredArgumentBuilder.<S, String>argument("message", StringArgumentType.greedyString())));
        ownNode = commands.getRoot().getChild("r");
    }

    private static void say(Component message) {
        Component line = message.copy().withStyle(ChatFormatting.RED);
        //#if <=26.1.2
        Minecraft.getInstance().getChatListener().handleSystemMessage(line, false);
        //#else
        Minecraft.getInstance().gui.chatListener().handleSystemMessage(line, false);
        //#endif
    }
}
