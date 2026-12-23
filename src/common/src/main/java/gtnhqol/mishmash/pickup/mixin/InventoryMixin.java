package gtnhqol.mishmash.pickup.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import gtnhqol.mishmash.pickup.PickupServer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The places that ask for an empty slot for a new stack. The answer is changed there, not in getFreeSlot itself, so
 * pick-block and other mods' uses of it stay as they are. Stacking onto a matching stack never asks.
 */
@Mixin(Inventory.class)
public abstract class InventoryMixin {

    /** Damaged items. */
    @WrapOperation(method = "add(ILnet/minecraft/world/item/ItemStack;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;getFreeSlot()I"))
    private int mishmash$pickupwholeStack(Inventory inventory, Operation<Integer> original,
            @Local(argsOnly = true) ItemStack stack) {
        return PickupServer.slotFor(inventory, stack, original.call(inventory));
    }

    /** Everything else. */
    @WrapOperation(method = "addResource(Lnet/minecraft/world/item/ItemStack;)I",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;getFreeSlot()I"))
    private int mishmash$pickupsplitStack(Inventory inventory, Operation<Integer> original,
            @Local(argsOnly = true) ItemStack stack) {
        return PickupServer.slotFor(inventory, stack, original.call(inventory));
    }

    /**
     * The crafting grid and the cursor stack going back as a screen closes. 1.7.10 dropped these, and picking them
     * up again put them in the main inventory.
     */
    //#if >=26.3
    @WrapOperation(method = "placeItemBackInInventory(Lnet/minecraft/world/item/ItemStack;ZLnet/minecraft/util/Prediction;)V",
                        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;getFreeSlot()I"))
    //#else
    @WrapOperation(method = "placeItemBackInInventory(Lnet/minecraft/world/item/ItemStack;Z)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;getFreeSlot()I"))
    //#endif
    private int mishmash$pickupputBack(Inventory inventory, Operation<Integer> original,
            @Local(argsOnly = true) ItemStack stack) {
        return PickupServer.slotForPutBack(inventory, stack, original.call(inventory));
    }
}
