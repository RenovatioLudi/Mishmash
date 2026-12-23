package gtnhqol.mishmash.logic;

/** Reads a typed command, without its slash, as "/r". */
public final class ReplyLine {

    private ReplyLine() {
    }

    /** The text after "r", empty for a bare "r", or null when the command is some other one. */
    public static String text(String command) {
        if (command.equals("r")) return "";
        return command.startsWith("r ") ? command.substring(2).trim() : null;
    }
}
