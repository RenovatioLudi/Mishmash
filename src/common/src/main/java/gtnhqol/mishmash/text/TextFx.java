package gtnhqol.mishmash.text;

/**
 * What a character is drawn with beyond what a vanilla {@code Style} can say. Rainbow and gradient are kept so a wrapped
 * line carries them on; {@code index} is the character's place in its string, which sets the wave's phase.
 * {@code gradientFrom} and {@code shadowRgb} are -1 when unset.
 */
public record TextFx(boolean rainbow, int gradientFrom, int gradientTo, boolean wave, boolean upsideDown,
        boolean shadow, int shadowRgb, int index) {

    /** How far a wave bobs: sine of the place in the string plus the time. */
    public float waveOffset(float amplitude) {
        double time = (System.nanoTime() & 0xFFFFFFFFFFFFL) * 5e-9;
        return (float) Math.sin(index * 0.5 + time) * amplitude;
    }
}
