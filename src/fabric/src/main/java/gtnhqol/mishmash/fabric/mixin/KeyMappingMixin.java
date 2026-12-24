package gtnhqol.mishmash.fabric.mixin;

//#if <=1.21.1
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.InputConstants;
import gtnhqol.mishmash.client.Keys;
import gtnhqol.mishmash.pickup.client.PickupClient;
import gtnhqol.mishmash.usekeys.UseKeys;
import java.util.Map;
import java.util.Set;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//#endif
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Up to 1.21.1 vanilla gives each key to one mapping only. This mod's mappings never enter that table, so whoever else
 * wants the key keeps it, and this mod tells its own mappings itself. It never moves another mapping's entry and never
 * asks who was told before it, so several mods doing this can share a key in any load order.
 * From 26.1 on every mapping of a key is told, and this mixin does nothing.
 */
@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin {
    //#if <=1.21.1

    /** This mod's keys that act through consumeClick or isDown. List only this mod's own names. */
    @Unique
    private static final Set<String> mishmash$PLAY = Set.of(UseKeys.KEY_EAT, UseKeys.KEY_DRINK, UseKeys.KEY_PEARL,
        UseKeys.KEY_TORCH, Keys.FAST_PLACE, PickupClient.KEY_TOGGLE);

    /** This mod's keys that are only matched against a screen's key event or read from the keyboard. */
    @Unique
    private static final Set<String> mishmash$SCREEN = Set.of();

    @Shadow @Final private static Map<String, KeyMapping> ALL;
    @Shadow @Final private static Map<InputConstants.Key, KeyMapping> MAP;
    @Shadow private InputConstants.Key key;
    @Shadow private int clickCount;

    @WrapOperation(method = "<init>(Ljava/lang/String;Lcom/mojang/blaze3d/platform/InputConstants$Type;ILjava/lang/String;)V",
            at = @At(value = "INVOKE", target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"),
            require = 0)
    private Object mishmash$add(Map<Object, Object> map, Object at, Object value, Operation<Object> put) {
        return mishmash$file(map, at, value, put);
    }

    @WrapOperation(method = "resetMapping",
            at = @At(value = "INVOKE", target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"),
            require = 0)
    private static Object mishmash$readd(Map<Object, Object> map, Object at, Object value, Operation<Object> put) {
        return mishmash$file(map, at, value, put);
    }

    /** The constructor also files the mapping under its name, which must still happen. */
    @Unique
    private static Object mishmash$file(Map<Object, Object> map, Object at, Object value, Operation<Object> put) {
        if (at instanceof InputConstants.Key && value instanceof KeyMapping mapping
                && (mishmash$PLAY.contains(mapping.getName()) || mishmash$SCREEN.contains(mapping.getName()))) {
            return null;
        }
        return put.call(map, at, value);
    }

    // At TAIL, so a mod that cancels click or set and tells every mapping itself (Visual Keyboard) is not doubled.
    @Inject(method = "click", at = @At("TAIL"))
    private static void mishmash$click(InputConstants.Key pressed, CallbackInfo ci) {
        for (String name : mishmash$PLAY) {
            KeyMapping ours = ALL.get(name);
            if (ours == null || MAP.get(pressed) == ours) continue;
            KeyMappingMixin mine = (KeyMappingMixin) (Object) ours;
            if (mine.key.equals(pressed)) mine.clickCount++;
        }
    }

    @Inject(method = "set", at = @At("TAIL"))
    private static void mishmash$set(InputConstants.Key changed, boolean down, CallbackInfo ci) {
        for (String name : mishmash$PLAY) {
            KeyMapping ours = ALL.get(name);
            if (ours == null || MAP.get(changed) == ours) continue;
            if (((KeyMappingMixin) (Object) ours).key.equals(changed)) ours.setDown(down);
        }
    }
    //#endif
}
