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

    private ReplyCommand() {
    }

    /** A player chat message that was shown. */
    public static void heard(ChatType.Bound bound, GameProfile from) {
        //#if <=1.20.1
        String key = bound.chatType().chat().translationKey();
        //#else
        String key = bound.chatType().value().chat().translationKey();
        //#endif
        if (!INCOMING.equals(key)) return;
        //#if <=1.21.1
        remember(from.getName());
        //#else
        remember(from.name());
        //#endif
    }

    /** A server that sends chat without signatures passes a whisper on as a system message. */
    public static void heardSystem(Component message) {
        if (!(message.getContents() instanceof TranslatableContents contents) || !INCOMING.equals(contents.getKey())
                || contents.getArgs().length == 0 || !(contents.getArgs()[0] instanceof Component from)) {
            return;
        }
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection == null) return;
        // the display name may carry a team prefix; its insertion is the bare name
        String insertion = from.getStyle().getInsertion();
        String shown = from.getString();
        for (PlayerInfo player : connection.getOnlinePlayers()) {
            //#if <=1.21.1
            String name = player.getProfile().getName();
            boolean blocked = Minecraft.getInstance().isBlocked(player.getProfile().getId());
            //#else
            String name = player.getProfile().name();
            boolean blocked = Minecraft.getInstance().isBlocked(player.getProfile().id());
            //#endif
            if (!blocked && (name.equals(insertion) || name.equals(shown))) {
                remember(name);
                return;
            }
        }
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
        if (commands == null) return false;
        CommandNode<?> node = commands.getRoot().getChild("r");
        // the server, or another mod, has its own /r
        if (node != null && node != ownNode) return false;
        if (heardOn.get() != connection) {
            say(Component.translatable("mishmash.reply.none"));
        } else if (text.isEmpty()) {
            say(Component.translatable("mishmash.reply.usage", sender));
        } else {
            connection.sendCommand("msg " + sender + " " + text);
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
