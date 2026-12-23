package gtnhqol.mishmash.pickup.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import gtnhqol.mishmash.pickup.GroundPickup;
import net.minecraft.world.entity.player.Inventory;
//#if >=26.1.2
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
//#else
import net.minecraft.world.entity.projectile.ThrownTrident;
//#endif
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A returning trident touching its owner: it stays in the world when the insert is refused. */
@Mixin(ThrownTrident.class)
public abstract class TridentMixin {

    @WrapOperation(method = "tryPickup",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Inventory;add(Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean mishmash$pickupfromGround(Inventory inventory, ItemStack stack, Operation<Boolean> original) {
        // with more than one, part could go in and the rest would vanish with the entity
        if (stack.getCount() != 1) return original.call(inventory, stack);
        ItemStack previous = GroundPickup.begin(stack);
        try {
            return original.call(inventory, stack);
        } finally {
            GroundPickup.end(previous);
        }
    }
}
