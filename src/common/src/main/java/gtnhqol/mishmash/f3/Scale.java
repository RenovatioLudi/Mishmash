package gtnhqol.mishmash.f3;

/** The size of the F3 text, apart from the GUI scale. */
public final class Scale {

    private Scale() {
    }

    /**
     * {@code setting} is -1 for the GUI scale, 0 for half the largest that fits the window, else that scale. Never above
     * the GUI scale.
     */
    public static int resolve(int setting, int guiScale, int windowWidth, int windowHeight) {
        if (setting < 0) return guiScale;
        int wanted = setting;
        if (setting == 0) {
            int largest = 1;
            while (windowWidth / (largest + 1) >= 320 && windowHeight / (largest + 1) >= 240) largest++;
            wanted = Math.max(1, largest / 2);
        }
        return Math.min(wanted, guiScale);
    }
}
