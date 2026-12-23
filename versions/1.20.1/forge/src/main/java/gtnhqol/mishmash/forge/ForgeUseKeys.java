package gtnhqol.mishmash.forge;

import com.mojang.blaze3d.platform.InputConstants;
import gtnhqol.mishmash.client.Keys;
import gtnhqol.mishmash.usekeys.UseKeys;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.Direction;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/** The use keys on Forge. Client only. */
final class ForgeUseKeys {

    private ForgeUseKeys() {
    }

    static void init(IEventBus modBus) {
        UseKeys.eat = key(UseKeys.KEY_EAT, InputConstants.KEY_G);
        UseKeys.drink = key(UseKeys.KEY_DRINK, InputConstants.KEY_V);
        UseKeys.pearl = key(UseKeys.KEY_PEARL, InputConstants.KEY_C);
        UseKeys.torch = key(UseKeys.KEY_TORCH, InputConstants.UNKNOWN.getValue());
        UseKeys.loaderToolCheck = (state, context) ->
                state.getToolModifiedState(context, ToolActions.AXE_STRIP, true) != null
                        || state.getToolModifiedState(context, ToolActions.AXE_SCRAPE, true) != null
                        || state.getToolModifiedState(context, ToolActions.AXE_WAX_OFF, true) != null
                        || context.getClickedFace() != Direction.DOWN
                                && context.getLevel().getBlockState(context.getClickedPos().above()).isAir()
                                && state.getToolModifiedState(context, ToolActions.SHOVEL_FLATTEN, true) != null;
        modBus.addListener((RegisterKeyMappingsEvent e) -> {
            e.register(UseKeys.eat);
            e.register(UseKeys.drink);
            e.register(UseKeys.pearl);
            e.register(UseKeys.torch);
        });
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> {
            if (e.phase == TickEvent.Phase.END) UseKeys.onClientTick();
        });
    }

    private static KeyMapping key(String name, int code) {
        return new KeyMapping(name, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, code, Keys.CATEGORY);
    }
}
