package gtnhqol.mishmash.usekeys;

import gtnhqol.mishmash.usekeys.client.Aids;
import java.util.function.BiPredicate;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Eating, potion and ender pearl keys and Torch Aid. The loader modules create the four keys, register them and call
 * {@link #onClientTick}; the mixins call the other two hooks. Client only.
 */
public final class UseKeys {

    public static final String KEY_EAT = "key.mishmash.eat";
    public static final String KEY_DRINK = "key.mishmash.drink";
    public static final String KEY_PEARL = "key.mishmash.pearl";
    public static final String KEY_TORCH = "key.mishmash.placeTorch";

    /** Set by the loader module before key registration. */
    public static KeyMapping eat;
    public static KeyMapping drink;
    public static KeyMapping pearl;
    public static KeyMapping torch;

    /** Set by the Forge and NeoForge modules: whether the held tool would change the block, by the loader's rules. */
    public static BiPredicate<BlockState, UseOnContext> loaderToolCheck;

    private static Aids aids;

    private UseKeys() {
    }

    public static boolean isOurs(KeyMapping key) {
        return key != null && (key == eat || key == drink || key == pearl || key == torch);
    }

    /** At the end of every client tick. */
    public static void onClientTick() {
        if (aids == null) aids = new Aids(Minecraft.getInstance());
        aids.tick();
    }

    /** At the start of the game's own "use item" (right click) handling. */
    public static void onStartUse() {
        if (aids != null) aids.onStartUse();
    }

    /** True while an aid is eating or drinking: the game must not let go because the use key is up. */
    public static boolean keepUsing() {
        return aids != null && aids.keepUsing();
    }
}
