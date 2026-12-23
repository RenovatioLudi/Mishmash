package gtnhqol.mishmash.pickup.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import gtnhqol.mishmash.pickup.GroundPickup;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** An item walked into: it stays on the ground when the insert is refused. */
@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {

    @WrapOperation(method = "playerTouch",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Inventory;add(Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean mishmash$pickupfromGround(Inventory inventory, ItemStack stack, Operation<Boolean> original) {
        ItemStack previous = GroundPickup.begin(stack);
        try {
            return original.call(inventory, stack);
        } finally {
            GroundPickup.end(previous);
        }
    }
}
