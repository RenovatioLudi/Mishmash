package gtnhqol.mishmash.neoforge;

import com.mojang.blaze3d.platform.InputConstants;
import gtnhqol.mishmash.usekeys.UseKeys;
import net.minecraft.client.KeyMapping;
//#if <=26.2
import net.minecraft.core.Direction;
//#endif
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;
//#if <=26.2
import net.neoforged.neoforge.common.ItemAbilities;
//#endif

/** The use keys on NeoForge. */
final class NeoForgeUseKeys {

    private NeoForgeUseKeys() {
    }

    //#if <=1.21.1
    static void client(IEventBus modBus, String category) {
    //#else
    static void client(IEventBus modBus, KeyMapping.Category category) {
    //#endif
        UseKeys.eat = key(UseKeys.KEY_EAT, InputConstants.KEY_G, category);
        UseKeys.drink = key(UseKeys.KEY_DRINK, InputConstants.KEY_V, category);
        UseKeys.pearl = key(UseKeys.KEY_PEARL, InputConstants.KEY_C, category);
        UseKeys.torch = key(UseKeys.KEY_TORCH, InputConstants.UNKNOWN.getValue(), category);
        //#if <=26.2
        // Since 26.3 NeoForge has no such actions: what a tool does is data on the item, read by the shared code.
        UseKeys.loaderToolCheck = (state, context) ->
                state.getToolModifiedState(context, ItemAbilities.AXE_STRIP, true) != null
                        || state.getToolModifiedState(context, ItemAbilities.AXE_SCRAPE, true) != null
                        || state.getToolModifiedState(context, ItemAbilities.AXE_WAX_OFF, true) != null
                        || context.getClickedFace() != Direction.DOWN
                                && context.getLevel().getBlockState(context.getClickedPos().above()).isAir()
                                && state.getToolModifiedState(context, ItemAbilities.SHOVEL_FLATTEN, true) != null;
        //#endif
        modBus.addListener((RegisterKeyMappingsEvent e) -> {
            e.register(UseKeys.eat);
            e.register(UseKeys.drink);
            e.register(UseKeys.pearl);
            e.register(UseKeys.torch);
        });
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> UseKeys.onClientTick());
    }

    //#if <=1.21.1
    private static KeyMapping key(String name, int code, String category) {
        return new KeyMapping(name, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, code, category);
    }
    //#elif <=26.2
    private static KeyMapping key(String name, int code, KeyMapping.Category category) {
        return new KeyMapping(name, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, code, category);
    }
    //#else
    private static KeyMapping key(String name, int code, KeyMapping.Category category) {
        return new KeyMapping(name, KeyConflictContext.IN_GAME, InputConstants.Type.KEYBOARD, code, category);
    }
    //#endif
}
