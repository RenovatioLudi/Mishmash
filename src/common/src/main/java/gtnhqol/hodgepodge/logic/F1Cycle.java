package gtnhqol.hodgepodge.logic;

/** F1 with "keep the hand" on: all shown, HUD hidden with the held item, both hidden, all shown. */
public final class F1Cycle {

    private enum State {
        SHOW_ALL,
        SHOW_HAND,
        HIDE_ALL
    }

    private State state = State.SHOW_ALL;

    /**
     * F1 was pressed.
     *
     * @param hidden  whether the HUD is hidden now
     * @param enabled the f1ShowHand setting
     * @return whether the HUD should be hidden after the press
     */
    public boolean toggle(boolean hidden, boolean enabled) {
        if (!enabled) {
            state = State.SHOW_ALL;
            return !hidden;
        }
        if (!hidden) {
            state = State.SHOW_HAND;
            return true;
        }
        if (state == State.SHOW_HAND) {
            state = State.HIDE_ALL;
            return true;
        }
        state = State.SHOW_ALL;
        return false;
    }

    /** Whether the held item should be hidden, asked while drawing it. */
    public boolean hidesHand(boolean hidden, boolean enabled) {
        if (!hidden) {
            // something else brought the HUD back; start the cycle again
            state = State.SHOW_ALL;
            return false;
        }
        return !(enabled && state == State.SHOW_HAND);
    }
}
