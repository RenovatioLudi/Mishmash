package gtnhqol.mishmash.fabric;

import com.mojang.blaze3d.platform.InputConstants;
import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.client.Keys;
import net.fabricmc.api.ClientModInitializer;
//#if <=1.21.1
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
//#else
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.resources.Identifier;
//#endif
import net.minecraft.client.KeyMapping;

/** The Fabric entry point (fabric.mod.json, "client"). {@link FabricEntry} has run already. */
public final class FabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // no default key, as in GT New Horizons
        int unbound = InputConstants.UNKNOWN.getValue();
        //#if <=1.21.1
        String category = Keys.CATEGORY;
        Keys.fastPlace = KeyBindingHelper.registerKeyBinding(new KeyMapping(Keys.FAST_PLACE,
                InputConstants.Type.KEYSYM, unbound, category));
        //#elif <=26.2
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(Mishmash.MODID, "main"));
        Keys.fastPlace = KeyMappingHelper.registerKeyMapping(new KeyMapping(Keys.FAST_PLACE,
                InputConstants.Type.KEYSYM, unbound, category));
        //#else
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(Mishmash.MODID, "main"));
        Keys.fastPlace = KeyMappingHelper.registerKeyMapping(new KeyMapping(Keys.FAST_PLACE,
                InputConstants.Type.KEYBOARD, unbound, category));
        //#endif
        Mishmash.load("pickup into inventory", () -> FabricPickup.client(category));
        Mishmash.load("the use keys", () -> FabricUseKeys.client(category));
    }
}
