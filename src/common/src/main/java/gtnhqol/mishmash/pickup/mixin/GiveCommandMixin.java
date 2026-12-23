package gtnhqol.mishmash.pickup.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import gtnhqol.mishmash.pickup.GroundPickup;
import net.minecraft.server.commands.GiveCommand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 1.7.10's /give dropped the item at the player's feet to be picked up, so it could be left there. The modern one
 * inserts it and drops what does not fit.
 */
@Mixin(GiveCommand.class)
public abstract class GiveCommandMixin {

    @WrapOperation(method = "giveItem",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Inventory;add(Lnet/minecraft/world/item/ItemStack;)Z"))
    private static boolean mishmash$pickupasFromGround(Inventory inventory, ItemStack stack,
            Operation<Boolean> original) {
        ItemStack previous = GroundPickup.begin(stack);
        try {
            return original.call(inventory, stack);
        } finally {
            GroundPickup.end(previous);
        }
    }
}
