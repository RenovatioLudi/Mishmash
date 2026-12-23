package gtnhqol.hodgepodge.logic;

/**
 * Hodgepodge's volume curve. On 1.7.10 it squares the Master Volume for every sound; the other sliders only for a sound
 * that is already playing while they are moved, so a new sound uses them as they are. This keeps the first.
 */
public final class VolumeCurve {

    private VolumeCurve() {
    }

    /**
     * Squares the Master Volume by multiplying by it a second time, rather than squaring what the game passes on: a mod
     * may have scaled that down (while the window is in the background, say), and its factor must not be squared.
     *
     * @param volume a volume the game has already multiplied by the master volume once
     * @param master the Master Volume slider as the player set it
     */
    public static float apply(float volume, float master) {
        return volume * master;
    }
}
