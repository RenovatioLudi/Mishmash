package gtnhqol.mishmash.pickup;

/** Which slot a new stack goes to, given what vanilla picked. Slots 0-8 are the hotbar, 9-35 the main inventory. */
public final class Router {

    public static final int HOTBAR_SIZE = 9;
    public static final int MAIN_END = 36;

    private Router() {
    }

    /**
     * @param vanillaSlot    the first empty slot, or -1 when there is none
     * @param firstMain      the first empty slot of 9-35, or -1
     * @param groundPickup   the caller keeps the item if it is refused (an item or arrow walked into)
     * @param creative       in creative, a refused stack is destroyed by the game, so it is never refused
     * @param hotbarFallback allowHotbarWhenInventoryFull
     * @return the slot to use; -1 leaves the item where it is
     */
    public static int choose(int vanillaSlot, int firstMain, boolean groundPickup, boolean creative,
            boolean hotbarFallback) {
        if (vanillaSlot < 0 || vanillaSlot >= HOTBAR_SIZE) return vanillaSlot;
        if (firstMain >= 0) return firstMain;
        if (!groundPickup || creative || hotbarFallback) return vanillaSlot;
        return -1;
    }
}
