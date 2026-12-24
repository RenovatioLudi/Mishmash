package gtnhqol.mishmash.waypoints.client;

import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.waypoints.ChatCoordinates;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

/** Makes coordinates in chat open a new waypoint in the installed map mod. */
public final class ChatWaypoints {

    /** Set by the loader. */
    public static boolean xaero;
    public static boolean journeyMap;

    private ChatWaypoints() {
    }

    private record Run(Style style, String text) {
    }

    /** The line with its coordinates clickable; the line itself when there is nothing to add. */
    public static Component link(Component message) {
        if (!Mishmash.settings.chatWaypoints || !(xaero || journeyMap) || message == null) return message;
        List<Run> runs = new ArrayList<>();
        //#if <=26.3
        message.visit((style, text) -> {
            runs.add(new Run(style, text));
            return Optional.empty();
        }, Style.EMPTY);
        //#else
        message.visitWithoutResult((style, text) -> {
            runs.add(new Run(style, text));
            return Optional.empty();
        }, Style.EMPTY);
        //#endif
        StringBuilder all = new StringBuilder();
        runs.forEach(run -> all.append(run.text()));
        String line = all.toString();
        if (line.contains("xaero-waypoint:") || line.contains("xaero_waypoint")) return message;

        List<ChatCoordinates.Found> found = new ArrayList<>(ChatCoordinates.find(line));
        found.removeIf(at -> linkedAlready(runs, at) || !xaero && at.labelled() && inBrackets(line, at));
        if (found.isEmpty()) return message;

        String sender = ChatCoordinates.sender(line);
        MutableComponent out = Component.empty();
        int offset = 0;
        for (Run run : runs) {
            int end = offset + run.text().length();
            int from = offset;
            // a section-sign code earlier in the run still colours what comes after a cut
            String codes = "";
            for (ChatCoordinates.Found at : found) {
                int start = Math.max(at.start(), from);
                int stop = Math.min(at.end(), end);
                if (start >= stop) continue;
                if (start > from) codes = add(out, codes, line.substring(from, start), run.style());
                codes = add(out, codes, line.substring(start, stop), linked(run.style(), sender, at));
                from = stop;
            }
            if (from < end) add(out, codes, line.substring(from, end), run.style());
            offset = end;
        }
        return out;
    }

    private static String add(MutableComponent out, String codes, String text, Style style) {
        out.append(Component.literal(codes + text).withStyle(style));
        String now = codes;
        for (int i = 0; i + 1 < text.length(); i++) {
            if (text.charAt(i) != '\u00a7') continue;
            char code = Character.toLowerCase(text.charAt(i + 1));
            // a colour or a reset ends the styles before it
            boolean restarts = "0123456789abcdefr".indexOf(code) >= 0;
            now = (restarts ? "" : now) + "\u00a7" + code;
        }
        return now;
    }

    private static boolean linkedAlready(List<Run> runs, ChatCoordinates.Found at) {
        int offset = 0;
        for (Run run : runs) {
            int end = offset + run.text().length();
            if (at.start() < end && at.end() > offset && run.style().getClickEvent() != null) return true;
            offset = end;
        }
        return false;
    }

    private static boolean inBrackets(String line, ChatCoordinates.Found at) {
        int open = line.lastIndexOf('[', at.start());
        return open >= 0 && line.indexOf(']', open) >= at.end();
    }

    private static Style linked(Style style, String sender, ChatCoordinates.Found at) {
        String command = xaero
                ? ChatCoordinates.xaeroCommand(sender, at)
                : ChatCoordinates.journeyMapCommand(sender, at, dimension());
        Component hover = Component.translatable("mishmash.waypoint.hover").withStyle(ChatFormatting.GREEN);
        //#if <=1.21.1
        return style.withUnderlined(true)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, hover));
        //#else
        return style.withUnderlined(true)
                .withClickEvent(new ClickEvent.RunCommand(command))
                .withHoverEvent(new HoverEvent.ShowText(hover));
        //#endif
    }

    private static String dimension() {
        //#if <=1.21.1
        return Minecraft.getInstance().level == null ? "minecraft:overworld"
                : Minecraft.getInstance().level.dimension().location().toString();
        //#else
        return Minecraft.getInstance().level == null ? "minecraft:overworld"
                : Minecraft.getInstance().level.dimension().identifier().toString();
        //#endif
    }
}
