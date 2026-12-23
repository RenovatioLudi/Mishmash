package gtnhqol.mishmash.usekeys.logic;

/**
 * What {@link Borrower} needs from the game. Slots 0-8 are the hotbar and 9-35 the main inventory.
 */
public interface Host {

    /** Whether an inventory click can be sent: alive, no other container open, nothing on the cursor. */
    boolean canClick();

    int selected();

    void select(int hotbar);

    /**
     * Which item is in a slot: its kind, potion, name and enchantments; "" when empty. Nothing that changes while the
     * item just sits there (count, durability, a mod's counters), or a sword hit would make it look like another one.
     */
    String itemAt(int slot);

    /** One "swap with hotbar" click. The server does it in one step, so no item is ever on the cursor. */
    void swap(int slot, int hotbar);

    /** Whether the player is in the middle of using an item (eating, drinking, blocking). */
    boolean isUsing();

    /** Whether that use is with the off hand. */
    boolean isUsingOffHand();

    /** Right click with the held item, without aiming at anything. */
    void useHeld();

    /** Let go of the item being used. */
    void stopUsing();
}
