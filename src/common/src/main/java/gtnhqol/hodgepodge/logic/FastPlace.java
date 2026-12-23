package gtnhqol.hodgepodge.logic;

/**
 * Hodgepodge's fast block placing rule. Once per tick, after the game has counted down the use delay and before it reads
 * the use key, while the player holds a block and looks at a block face:
 * <ul>
 * <li>aiming at a new position that is not the block just placed against the last face: no delay;</li>
 * <li>no delay left and still on the same face: wait four ticks.</li>
 * </ul>
 * So holding use on one face places a single block.
 */
public final class FastPlace {

    private int lastX;
    private int lastY;
    private int lastZ;
    // the outward direction of the last face; all zero until the first one
    private int lastFaceX;
    private int lastFaceY;
    private int lastFaceZ;

    /**
     * {@link #update} for a caller that runs before the countdown.
     *
     * @param delay the ticks left as they stand, not yet counted down for this tick
     * @return what to store, so that the countdown leaves the delay the rule asks for
     */
    public int beforeCountdown(int delay, int x, int y, int z, int faceX, int faceY, int faceZ) {
        int left = Math.max(0, delay - 1);
        int next = update(left, x, y, z, faceX, faceY, faceZ);
        if (next == left) return delay;
        return next == 0 ? 0 : next + 1;
    }

    /**
     * @param delay the ticks left before a held use key places again
     * @return the new value
     */
    public int update(int delay, int x, int y, int z, int faceX, int faceY, int faceZ) {
        boolean same = x == lastX && y == lastY && z == lastZ;
        boolean front = x == lastX + lastFaceX && y == lastY + lastFaceY && z == lastZ + lastFaceZ;
        if (delay > 0 && !same && !front) {
            delay = 0;
        } else if (delay == 0 && same && faceX == lastFaceX && faceY == lastFaceY && faceZ == lastFaceZ) {
            delay = 4;
        }
        lastX = x;
        lastY = y;
        lastZ = z;
        lastFaceX = faceX;
        lastFaceY = faceY;
        lastFaceZ = faceZ;
        return delay;
    }
}
