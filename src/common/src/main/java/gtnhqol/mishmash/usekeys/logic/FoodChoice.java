package gtnhqol.mishmash.usekeys.logic;

import java.util.List;

/** Which food Eating Aid eats. The rules are those of Zyin's HUD 1.3.7 (Minecraft 1.7.10). */
public final class FoodChoice {

    /** HARMFUL is a last resort, RAW and GOLDEN are skipped unless their option is on. */
    public enum Kind { NORMAL, STEW, HARMFUL, RAW, GOLDEN }

    /**
     * @param slot               inventory slot, 0-8 hotbar and 9-35 main inventory
     * @param saturationModifier saturation points divided by twice the nutrition, the number 1.7.10 compared
     */
    public record Food(int slot, int nutrition, float saturationModifier, Kind kind) {
    }

    public record Options(boolean basic, boolean golden, boolean raw, boolean hotbarFirst, boolean pvpSoup) {
    }

    private FoodChoice() {
    }

    /** The order 1.7.10 looked in: the hotbar from right to left, then the main inventory from its last slot. */
    public static int[] scanOrder() {
        int[] order = new int[36];
        int i = 0;
        for (int slot = 8; slot >= 0; slot--) order[i++] = slot;
        for (int slot = 35; slot >= 9; slot--) order[i++] = slot;
        return order;
    }

    /** @param foods in {@link #scanOrder} order. @return the slot to eat from, or -1 */
    public static int choose(List<Food> foods, int foodLevel, Options o) {
        return o.basic ? strongest(foods, o) : bestFit(foods, foodLevel, o);
    }

    /** Basic mode: the highest saturation modifier. */
    private static int strongest(List<Food> foods, Options o) {
        int best = -1;
        float bestValue = 0;
        for (Food food : foods) {
            if (o.hotbarFirst && best >= 0 && best < 9 && food.slot >= 9) return best;
            float value = food.saturationModifier;
            if (o.pvpSoup && food.kind == Kind.STEW) {
                value = 1000f;
            } else if (food.kind == Kind.GOLDEN) {
                if (!o.golden) continue;
                value = 0.0001f;
            } else if (food.kind == Kind.HARMFUL) {
                value = 0.0002f;
            } else if (food.kind == Kind.RAW) {
                if (!o.raw) continue;
                value = 0.0003f;
            }
            if (value > bestValue) {
                best = food.slot;
                bestValue = value;
            }
        }
        return best;
    }

    /** Intelligent mode: waste the least hunger, then restore the most. */
    private static int bestFit(List<Food> foods, int foodLevel, Options o) {
        int best = -1;
        int bestOvereat = 999;
        int bestEat = -999;
        for (Food food : foods) {
            if (o.hotbarFirst && best >= 0 && best < 9 && food.slot >= 9) return best;
            int eat = food.nutrition;
            int overeat = Math.max(0, eat - (20 - foodLevel));
            if (o.pvpSoup && food.kind == Kind.STEW) {
                overeat = -1000;
            } else if (food.kind == Kind.GOLDEN) {
                if (!o.golden) continue;
                overeat = 999;
            } else if (food.kind == Kind.HARMFUL) {
                overeat = 998;
            } else if (food.kind == Kind.RAW) {
                if (!o.raw) continue;
                overeat = 997;
            }
            if (overeat < bestOvereat || (overeat == bestOvereat && eat > bestEat)) {
                best = food.slot;
                bestOvereat = overeat;
                bestEat = eat;
            }
        }
        return best;
    }
}
