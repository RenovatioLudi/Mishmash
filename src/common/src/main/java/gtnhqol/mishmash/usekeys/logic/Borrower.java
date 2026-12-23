package gtnhqol.mishmash.usekeys.logic;

/**
 * Puts an item in the player's hand for as long as it is needed, then puts everything back.
 *
 * <p>An item leaves the main inventory with one swap click and returns with one swap click. The second click is only
 * sent if the slot it came from still holds what was swapped into it, or the borrowed item is still in the hand and
 * not already back home. Otherwise (the server refused the first click, the player or a plugin moved things, the
 * player died) nothing is clicked: the items stay where they are.
 */
public final class Borrower {

    public enum Use { NONE, EAT, DRINK, PEARL, SOUP, TORCH }

    private enum Phase { IDLE, USING, EQUIPPED, RETURNING }

    /** Ticks to keep looking for the swapped item while clicks are possible, before giving up. A slow server can show the old inventory for a while. */
    static final int MISS_LIMIT = 200;
    /** Ticks after which a pending return is dropped however it stands. */
    static final int GIVE_UP = 1200;

    private final Host host;
    private Phase phase = Phase.IDLE;
    private Use use = Use.NONE;
    /** The main inventory slot the item came from, or -1 when it was on the hotbar already. */
    private int from = -1;
    private int hotbar;
    private int previous;
    private String displaced = "";
    private String borrowed = "";
    private boolean switched;
    private int age;
    private int quiet;
    private int misses;
    private int delay;
    private int timeout;

    public Borrower(Host host) {
        this.host = host;
    }

    public boolean idle() {
        return phase == Phase.IDLE;
    }

    /** True while this class keeps the use key "held": the game must not let go of the item. */
    public boolean holdsUse() {
        return phase == Phase.USING;
    }

    /** True while the Torch Aid's torch is in hand. */
    public boolean equipped() {
        return phase == Phase.EQUIPPED;
    }

    /** What is being eaten or drunk right now. */
    public Use using() {
        return phase == Phase.USING ? use : Use.NONE;
    }

    /**
     * Eats or drinks the item in {@code slot}: it stays in hand until the server says it is used up.
     *
     * @param delay   ticks to wait afterwards before putting things back
     * @param timeout ticks after which a use that never ends is let go
     */
    public boolean startHeld(Use kind, int slot, int delay, int timeout) {
        if (!take(kind, slot, host.selected())) return false;
        host.useHeld();
        phase = Phase.USING;
        this.delay = delay;
        this.timeout = timeout;
        return true;
    }

    /**
     * Right clicks once with the item in {@code slot} and gives the previous selection back at once.
     *
     * @param via the hotbar slot an item from the main inventory goes through
     */
    public boolean useOnce(Use kind, int slot, int via, int delay) {
        int before = host.selected();
        if (!take(kind, slot, via)) return false;
        host.useHeld();
        host.select(before);
        if (from >= 0) returnLater(delay);
        return true;
    }

    /** Holds the item in {@code slot} until {@link #unequip}. */
    public boolean equip(Use kind, int slot) {
        if (!take(kind, slot, host.selected())) return false;
        phase = Phase.EQUIPPED;
        return true;
    }

    public void unequip() {
        if (phase != Phase.EQUIPPED) return;
        if (giveBack()) reset();
        else returnLater(0);
    }

    /** Stops whatever is going on and puts things back now. False when that has to wait: start nothing new then. */
    public boolean finish() {
        if (phase == Phase.IDLE) return true;
        if (phase == Phase.USING && host.isUsing()) host.stopUsing();
        if (giveBack()) {
            reset();
            return true;
        }
        // Already waiting: keep the give-up timers running, or repeated key presses would keep it waiting for ever.
        if (phase == Phase.RETURNING) delay = 0;
        else returnLater(0);
        return false;
    }

    /** Once per client tick. */
    public void tick() {
        switch (phase) {
            case USING -> {
                if (host.selected() != hotbar) {
                    switched = true; // the player picked another slot: that ends the meal, and the choice stands
                    if (host.isUsing()) host.stopUsing();
                    returnLater(delay);
                } else if (!host.isUsing()) {
                    returnLater(delay);
                } else if (++age > timeout) {
                    host.stopUsing();
                    returnLater(delay);
                }
            }
            case RETURNING -> {
                if (++age > GIVE_UP) {
                    reset();
                } else if (host.isUsing() && !host.isUsingOffHand()) { // a raised shield does not hold the return up
                    quiet = 0;
                } else if (++quiet >= delay) {
                    if (giveBack()) reset();
                    else if (host.canClick() && ++misses > MISS_LIMIT) reset();
                }
            }
            default -> {
            }
        }
    }

    /** Forgets everything, for a new connection. */
    public void reset() {
        phase = Phase.IDLE;
        use = Use.NONE;
        from = -1;
        displaced = borrowed = "";
        switched = false;
        age = quiet = misses = 0;
    }

    private boolean take(Use kind, int slot, int via) {
        if (phase != Phase.IDLE || slot < 0 || slot > 35) return false;
        if (slot > 8 && !host.canClick()) return false;
        reset();
        use = kind;
        previous = host.selected();
        if (slot <= 8) {
            hotbar = slot;
            host.select(slot);
        } else {
            from = slot;
            hotbar = via;
            host.select(via);
            borrowed = host.itemAt(slot);
            displaced = host.itemAt(via);
            host.swap(slot, via);
        }
        return true;
    }

    private void returnLater(int ticks) {
        phase = Phase.RETURNING;
        delay = ticks;
        age = quiet = misses = 0;
    }

    private boolean giveBack() {
        if (from < 0) {
            if (!switched && host.selected() == hotbar) host.select(previous);
            return true;
        }
        if (!host.canClick()) return false;
        // On a slow server the client may not have seen its own last click when this one was taken, and then
        // "displaced" names the wrong item. The borrowed item still in the hand says the swap happened.
        // A used up item with nothing displaced: the click swaps two empty slots, and if the client only thinks the
        // hand is empty, it still brings the item home.
        boolean stillInHand = host.itemAt(hotbar).equals(borrowed) && !host.itemAt(from).equals(borrowed);
        // With nothing moved out of the hand, nothing is owed back to it, so another item in the slot it came from (pickup
        // into inventory can put one there) does not keep the keys waiting. The borrowed item seen there again is not
        // that: a slow server can show the client its inventory from before the first click.
        if (!stillInHand && !host.itemAt(from).equals(displaced)) {
            return displaced.isEmpty() && !host.itemAt(from).equals(borrowed);
        }
        // The client can believe a drink is over while the server is still at it, and the server carries a use on
        // over to another item of the same kind (every potion is one). Letting go first stops it drinking what goes
        // back into the hand.
        if ((use == Use.EAT || use == Use.DRINK) && !host.isUsing()) host.stopUsing();
        host.swap(from, hotbar);
        return true;
    }
}
