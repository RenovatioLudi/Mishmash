package gtnhqol.mishmash.usekeys.logic;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** Which potion Potion Aid drinks. The rules are those of Zyin's HUD 1.3.7. */
public final class PotionChoice {

    /** The six effects Potion Aid drinks for. */
    public enum Effect { FIRE_RESISTANCE, HEAL, REGENERATION, SPEED, STRENGTH, INVISIBILITY }

    /** A drinkable potion, by the first effect it has. */
    public record Potion(int slot, Effect effect) {
    }

    private PotionChoice() {
    }

    /** The order 1.7.10 looked in: the main inventory, then the hotbar. The last one found of an effect wins. */
    public static int[] scanOrder() {
        int[] order = new int[36];
        int i = 0;
        for (int slot = 9; slot <= 35; slot++) order[i++] = slot;
        for (int slot = 0; slot <= 8; slot++) order[i++] = slot;
        return order;
    }

    /** @param potions in {@link #scanOrder} order. @return the slot to drink from, or -1 */
    public static int choose(List<Potion> potions, Set<Effect> active, boolean onFire, boolean injured) {
        int[] slot = new int[Effect.values().length];
        java.util.Arrays.fill(slot, -1);
        for (Potion potion : potions) slot[potion.effect.ordinal()] = potion.slot;

        EnumSet<Effect> wanted = EnumSet.noneOf(Effect.class);
        if (onFire && !active.contains(Effect.FIRE_RESISTANCE)) wanted.add(Effect.FIRE_RESISTANCE);
        if (injured) wanted.add(Effect.HEAL);
        if (injured && !active.contains(Effect.REGENERATION)) wanted.add(Effect.REGENERATION);
        if (!active.contains(Effect.SPEED)) wanted.add(Effect.SPEED);
        if (!active.contains(Effect.STRENGTH)) wanted.add(Effect.STRENGTH);
        if (!active.contains(Effect.INVISIBILITY)) wanted.add(Effect.INVISIBILITY);

        for (Effect effect : wanted) { // an EnumSet iterates in priority order
            if (slot[effect.ordinal()] >= 0) return slot[effect.ordinal()];
        }
        return -1;
    }
}
