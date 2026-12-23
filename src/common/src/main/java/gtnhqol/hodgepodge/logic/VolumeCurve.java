package gtnhqol.hodgepodge.logic;

/**
 * Hodgepodge's volume curve. On 1.7.10 it squares the Master Volume for every sound; the other sliders only for a sound
 * that is already playing while they are moved, so a new sound uses them as they are. This keeps the first.
 */
public final class VolumeCurve {

    private VolumeCurve() {
    }

    /** The gain for the Master Volume slider. */
    public static float master(float master) {
        return (float) Math.pow(master, 2);
    }

    /** The same for a game that has already multiplied the master volume, once, into a sound's volume. */
    public static float withMaster(float volume, float master) {
        return volume * master;
    }
}
