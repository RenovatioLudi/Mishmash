package gtnhqol.mishmash.fabric.mixin;

//#if <=1.21.1
import com.mojang.blaze3d.platform.InputConstants;
import gtnhqol.mishmash.usekeys.UseKeys;
import java.util.Map;
import java.util.Set;
//#endif
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
//#if <=1.21.1
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//#endif

/**
 * Up to 1.21.1 vanilla gives each key to one mapping only. Our keys share with others (C saves the creative hotbar),
 * so they must neither take a key away nor go without it: the other mapping keeps the table entry and ours is told too.
 * From 26.1 on every mapping of a key is told, and this mixin does nothing.
 */
@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin {
    //#if <=1.21.1

    @Shadow @Final private static Map<String, KeyMapping> ALL;
    @Shadow @Final private static Map<InputConstants.Key, KeyMapping> MAP;
    @Shadow private InputConstants.Key key;
    @Shadow private int clickCount;

    @Unique
    private static final Set<String> mishmash$VANILLA = Set.of(KeyMapping.CATEGORY_MOVEMENT,
        KeyMapping.CATEGORY_MISC, KeyMapping.CATEGORY_MULTIPLAYER, KeyMapping.CATEGORY_GAMEPLAY,
        KeyMapping.CATEGORY_INVENTORY, KeyMapping.CATEGORY_INTERFACE, KeyMapping.CATEGORY_CREATIVE);

    /** Who the game is about to tell. Read before it does, because another mod may move the entry afterwards. */
    @Unique
    private static KeyMapping mishmash$told;

    @Unique
    private static KeyMapping[] mishmash$ours() {
        return new KeyMapping[] {UseKeys.eat, UseKeys.drink, UseKeys.pearl, UseKeys.torch};
    }

    /**
     * When the table is rebuilt, hands each entry that one of ours got to another mapping of the same key. The game's
     * own mapping comes first: it can only be told through the table.
     */
    @Inject(method = "resetMapping", at = @At("TAIL"))
    private static void mishmash$yield(CallbackInfo ci) {
        for (KeyMapping ours : mishmash$ours()) {
            if (ours == null) continue;
            InputConstants.Key bound = ((KeyMappingMixin) (Object) ours).key;
            if (!UseKeys.isOurs(MAP.get(bound))) continue;
            KeyMapping next = null;
            for (KeyMapping other : ALL.values()) {
                if (UseKeys.isOurs(other) || !((KeyMappingMixin) (Object) other).key.equals(bound)) continue;
                next = other;
                if (mishmash$VANILLA.contains(other.getCategory())) break;
            }
            if (next != null) MAP.put(bound, next);
        }
    }

    @Inject(method = "click", at = @At("HEAD"))
    private static void mishmash$beforeClick(InputConstants.Key pressed, CallbackInfo ci) {
        mishmash$told = MAP.get(pressed);
    }

    @Inject(method = "click", at = @At("TAIL"))
    private static void mishmash$click(InputConstants.Key pressed, CallbackInfo ci) {
        for (KeyMapping ours : mishmash$ours()) {
            if (ours == null || mishmash$told == ours) continue;
            KeyMappingMixin mine = (KeyMappingMixin) (Object) ours;
            if (mine.key.equals(pressed)) mine.clickCount++;
        }
    }

    @Inject(method = "set", at = @At("HEAD"))
    private static void mishmash$beforeSet(InputConstants.Key changed, boolean down, CallbackInfo ci) {
        mishmash$told = MAP.get(changed);
    }

    @Inject(method = "set", at = @At("TAIL"))
    private static void mishmash$set(InputConstants.Key changed, boolean down, CallbackInfo ci) {
        for (KeyMapping ours : mishmash$ours()) {
            if (ours == null || mishmash$told == ours) continue;
            if (((KeyMappingMixin) (Object) ours).key.equals(changed)) ours.setDown(down);
        }
    }
    //#endif
}
