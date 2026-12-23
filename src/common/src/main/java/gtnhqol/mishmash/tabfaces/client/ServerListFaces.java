package gtnhqol.mishmash.tabfaces.client;

//#if <=1.21.1
import com.mojang.authlib.GameProfile;
//#endif
import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.tabfaces.Lines;
import gtnhqol.mishmash.tabfaces.mixin.ClientTextTooltipAccessor;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTextTooltip;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.network.chat.Component;
//#if >=26.1.2
import net.minecraft.server.players.NameAndId;
//#endif
import net.minecraft.util.FormattedCharSequence;

/** Puts the faces into a tooltip that is a server entry's player list. */
public final class ServerListFaces {

    private ServerListFaces() {
    }

    /** The tooltip's lines, with faces where there are any; the list itself when it isn't a player list. */
    public static List<ClientTooltipComponent> addFaces(List<ClientTooltipComponent> lines) {
        //#if <=26.1.2
        var current = Minecraft.getInstance().screen;
        //#else
        var current = Minecraft.getInstance().gui.screen();
        //#endif
        if (!Mishmash.settings.enableFacesInServerMenu || !(current instanceof JoinMultiplayerScreen screen)) {
            return lines;
        }
        List<FormattedCharSequence> sequences = new ArrayList<>(lines.size());
        List<String> text = new ArrayList<>(lines.size());
        for (ClientTooltipComponent line : lines) {
            // the second test is for the accessor not having applied: no faces then, rather than a crash
            if (!(line instanceof ClientTextTooltip && line instanceof ClientTextTooltipAccessor accessor)) return lines;
            FormattedCharSequence sequence = accessor.mishmash$facestext();
            sequences.add(sequence);
            text.add(plain(sequence));
        }

        ServerList servers = screen.getServers();
        List<ServerData> entries = new ArrayList<>();
        List<List<String>> playerLists = new ArrayList<>();
        for (int i = 0; i < servers.size(); i++) {
            ServerData server = servers.get(i);
            entries.add(server);
            playerLists.add(server.playerList.stream().map(line -> plain(line.getVisualOrderText())).toList());
        }
        int found = Lines.match(text, playerLists);
        if (found < 0) return lines;
        ServerData server = entries.get(found);
        if (server.players == null) return lines;

        //#if <=1.21.1
        List<GameProfile> sample = server.players.sample();
        List<String> names = sample.stream().map(GameProfile::getName).toList();
        //#else
        List<NameAndId> sample = server.players.sample();
        List<String> names = sample.stream().map(NameAndId::name).toList();
        //#endif

        List<ClientTooltipComponent> result = new ArrayList<>(lines);
        for (int i = 0; i < result.size(); i++) {
            // getString() keeps the formatting codes, which is how Lines spots a formatted line
            int player = Lines.sampleIndex(server.playerList.get(i).getString(), names);
            if (player < 0) continue;
            //#if <=1.21.1
            var skin = Skins.get(sample.get(player).getId(), names.get(player));
            //#else
            var skin = Skins.get(sample.get(player).id(), names.get(player));
            //#endif
            if (skin != null) result.set(i, new FaceLine(sequences.get(i), skin));
        }
        return result;
    }

    private static String plain(FormattedCharSequence sequence) {
        StringBuilder text = new StringBuilder();
        sequence.accept((index, style, codePoint) -> {
            text.appendCodePoint(codePoint);
            return true;
        });
        return text.toString();
    }
}
