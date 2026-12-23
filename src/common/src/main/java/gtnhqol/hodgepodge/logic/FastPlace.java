package gtnhqol.hodgepodge.logic;

/**
 * Hodgepodge's fast block placing rule. Run once per tick, before the game counts down the use delay, while the player
 * holds a block and looks at a block face:
 * <ul>
 * <li>aiming at a new position that is not the block just placed against the last face: no delay;</li>
 * <li>no delay left and still on the same face: wait four ticks.</li>
 * </ul>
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
