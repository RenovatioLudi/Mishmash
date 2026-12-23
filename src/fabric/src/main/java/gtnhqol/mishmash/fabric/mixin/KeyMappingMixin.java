package gtnhqol.mishmash.fabric.mixin;

//#if <=1.21.1
import com.mojang.blaze3d.platform.InputConstants;
import gtnhqol.mishmash.usekeys.UseKeys;
import java.util.Map;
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
    private static KeyMapping[] mishmash$ours() {
        return new KeyMapping[] {UseKeys.eat, UseKeys.drink, UseKeys.pearl, UseKeys.torch};
    }

    /** Hands each table entry that one of ours took back to the other mapping that wants the key. */
    @Unique
    private static void mishmash$yield() {
        for (KeyMapping ours : mishmash$ours()) {
            if (ours == null) continue;
            InputConstants.Key bound = ((KeyMappingMixin) (Object) ours).key;
            if (!UseKeys.isOurs(MAP.get(bound))) continue;
            for (KeyMapping other : ALL.values()) {
                if (!UseKeys.isOurs(other) && ((KeyMappingMixin) (Object) other).key.equals(bound)) {
                    MAP.put(bound, other);
                    break;
                }
            }
        }
    }

    @Inject(method = "click", at = @At("TAIL"))
    private static void mishmash$click(InputConstants.Key pressed, CallbackInfo ci) {
        mishmash$yield();
        for (KeyMapping ours : mishmash$ours()) {
            if (ours == null || MAP.get(pressed) == ours) continue;
            KeyMappingMixin mine = (KeyMappingMixin) (Object) ours;
            if (mine.key.equals(pressed)) mine.clickCount++;
        }
    }

    @Inject(method = "set", at = @At("TAIL"))
    private static void mishmash$set(InputConstants.Key changed, boolean down, CallbackInfo ci) {
        mishmash$yield();
        for (KeyMapping ours : mishmash$ours()) {
            if (ours == null || MAP.get(changed) == ours) continue;
            if (((KeyMappingMixin) (Object) ours).key.equals(changed)) ours.setDown(down);
        }
    }
    //#endif
}
