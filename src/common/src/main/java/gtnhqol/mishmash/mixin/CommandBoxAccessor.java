package gtnhqol.mishmash.mixin;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 26.4 no longer hands out the command list itself. */
@Mixin(CommandBox.class)
public interface CommandBoxAccessor {

    @Accessor("dispatcher")
    CommandDispatcher<?> mishmash$dispatcher();
}
