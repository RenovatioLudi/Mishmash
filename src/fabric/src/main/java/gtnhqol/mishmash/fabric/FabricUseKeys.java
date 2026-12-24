package gtnhqol.mishmash.fabric;

import com.mojang.blaze3d.platform.InputConstants;
import gtnhqol.mishmash.usekeys.UseKeys;
//#if <=1.21.1
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
//#endif
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//#if <=1.21.1
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
//#else
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//#endif
import net.minecraft.client.KeyMapping;

/** The use keys on Fabric. */
final class FabricUseKeys {

    private FabricUseKeys() {
    }

    //#if <=1.21.1
    static void client(String category) {
    //#else
    static void client(KeyMapping.Category category) {
    //#endif
        UseKeys.eat = register(UseKeys.KEY_EAT, InputConstants.KEY_G, category);
        UseKeys.drink = register(UseKeys.KEY_DRINK, InputConstants.KEY_V, category);
        UseKeys.pearl = register(UseKeys.KEY_PEARL, InputConstants.KEY_C, category);
        UseKeys.torch = register(UseKeys.KEY_TORCH, InputConstants.UNKNOWN.getValue(), category);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> UseKeys.onClientTick());
        //#if <=1.21.1
        // Without an options.txt (first launch) the game never rebuilds the key table, so KeyMappingMixin
        // would not get its turn to hand shared keys over.
        ClientLifecycleEvents.CLIENT_STARTED.register(mc -> KeyMapping.resetMapping());
        //#endif
    }

    //#if <=1.21.1
    private static KeyMapping register(String name, int code, String category) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(name, InputConstants.Type.KEYSYM, code, category));
    }
    //#elif <=26.2
    private static KeyMapping register(String name, int code, KeyMapping.Category category) {
        return KeyMappingHelper.registerKeyMapping(new KeyMapping(name, InputConstants.Type.KEYSYM, code, category));
    }
    //#else
    private static KeyMapping register(String name, int code, KeyMapping.Category category) {
        return KeyMappingHelper.registerKeyMapping(new KeyMapping(name, InputConstants.Type.KEYBOARD, code, category));
    }
    //#endif
}
