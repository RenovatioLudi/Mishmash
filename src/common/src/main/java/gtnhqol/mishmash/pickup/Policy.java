package gtnhqol.mishmash.pickup;

import gtnhqol.mishmash.pickup.Choices.Choice;

/** What is in force for a player, and how it is said. No Minecraft in here. */
public final class Policy {

    private Policy() {
    }

    /** A choice made on this server outranks the preference offered at login, which outranks the server. */
    public static Choice choice(Choice stored, Boolean offered) {
        if (stored != null) return stored;
        if (offered == null) return Choice.SERVER;
        return offered ? Choice.ON : Choice.OFF;
    }

    public static boolean effective(boolean serverEnabled, boolean locked, Choice choice) {
        if (locked || choice == Choice.SERVER) return serverEnabled;
        return choice == Choice.ON;
    }

    public static String describe(boolean enabled, boolean locked, Choice choice) {
        String state = enabled ? "ON" : "OFF";
        if (locked) return "Pickup into inventory: " + state + " (locked by the server).";
        if (choice == Choice.SERVER) return "Pickup into inventory: " + state + " (following the server default).";
        return "Pickup into inventory: " + state + " (your setting).";
    }

    /** What {@code /pickupinv <argument>} asks for, or null when it is not one of the words. */
    public static Choice parse(String argument) {
        switch (argument.toLowerCase(java.util.Locale.ROOT)) {
            case "on":
            case "true":
                return Choice.ON;
            case "off":
            case "false":
                return Choice.OFF;
            case "server":
            case "default":
            case "reset":
                return Choice.SERVER;
            default:
                return null;
        }
    }
}
