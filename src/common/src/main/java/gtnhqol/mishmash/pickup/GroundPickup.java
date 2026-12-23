package gtnhqol.mishmash.pickup;

import net.minecraft.world.item.ItemStack;

/**
 * Marks a stack that can be refused a slot (allowHotbarWhenInventoryFull=false) because its caller keeps it on the
 * ground when the insert fails: an item or arrow being collected, and the two cases 1.7.10 sent by way of the ground,
 * {@code /give} and a screen closing. Other callers of Inventory.add may ignore the answer, and refusing them would
 * destroy the stack.
 *
 * <p>The mark is the stack itself, not a flag, so that something inserted by another mod from inside a pickup is not
 * taken for the pickup.
 */
public final class GroundPickup {

    private static final ThreadLocal<ItemStack> MARK = new ThreadLocal<>();

    private static final ThreadLocal<Boolean> CLEARING_GRID = new ThreadLocal<>();

    private GroundPickup() {
    }

    /** The recipe book emptying the crafting grid, which is not a screen closing: nothing is dropped there. */
    public static void clearingGrid(Runnable clear) {
        CLEARING_GRID.set(true);
        try {
            clear.run();
        } finally {
            CLEARING_GRID.remove();
        }
    }

    public static boolean isClearingGrid() {
        return CLEARING_GRID.get() != null;
    }

    /** Returns what to hand back to {@link #end}. */
    public static ItemStack begin(ItemStack stack) {
        ItemStack previous = MARK.get();
        MARK.set(stack);
        return previous;
    }

    public static void end(ItemStack previous) {
        if (previous == null) MARK.remove();
        else MARK.set(previous);
    }

    public static boolean is(ItemStack stack) {
        return stack != null && MARK.get() == stack;
    }
}
