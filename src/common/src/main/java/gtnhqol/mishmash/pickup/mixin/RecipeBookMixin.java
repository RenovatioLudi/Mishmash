package gtnhqol.mishmash.pickup.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import gtnhqol.mishmash.pickup.GroundPickup;
import net.minecraft.recipebook.ServerPlaceRecipe;
import org.spongepowered.asm.mixin.Mixin;

/** The recipe book makes room by moving the grid back to the inventory, with the screen still open. */
@Mixin(ServerPlaceRecipe.class)
public abstract class RecipeBookMixin {

    @WrapMethod(method = "clearGrid")
    private void mishmash$pickupclearingGrid(Operation<Void> original) {
        GroundPickup.clearingGrid(() -> original.call());
    }
}
