package gtnhqol.hodgepodge.logic;

/** The wait between two music tracks, in ticks. */
public final class MusicDelay {

    private MusicDelay() {
    }

    /** Menu, credits and Ender Dragon music keep vanilla's timing. */
    public static boolean keepsVanillaTiming(String soundEvent) {
        return "minecraft:music.menu".equals(soundEvent)
                || "minecraft:music.credits".equals(soundEvent)
                || "minecraft:music.dragon".equals(soundEvent);
    }

    public static int shortest(int minSeconds) {
        return minSeconds * 20;
    }

    public static int longest(int minSeconds, int maxSeconds) {
        return Math.max(minSeconds, maxSeconds) * 20;
    }
}
