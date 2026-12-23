package gtnhqol.hodgepodge.fabric;

import com.mojang.blaze3d.platform.InputConstants;
import gtnhqol.hodgepodge.Hodgepodge;
import net.fabricmc.api.ClientModInitializer;
//#if <=1.21.1
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
//#else
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.resources.Identifier;
//#endif
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;

/** The Fabric entry point (fabric.mod.json, "client"). */
public final class FabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        Hodgepodge.init(FabricLoader.getInstance().getConfigDir());
        // no default key, as in GT New Horizons
        int unbound = InputConstants.UNKNOWN.getValue();
        //#if <=1.21.1
        Hodgepodge.fastPlaceKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(Hodgepodge.KEY_FAST_PLACE,
                InputConstants.Type.KEYSYM, unbound, Hodgepodge.CATEGORY));
        //#elif <=26.2
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(Hodgepodge.MODID, "main"));
        Hodgepodge.fastPlaceKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(Hodgepodge.KEY_FAST_PLACE,
                InputConstants.Type.KEYSYM, unbound, category));
        //#else
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(Hodgepodge.MODID, "main"));
        Hodgepodge.fastPlaceKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(Hodgepodge.KEY_FAST_PLACE,
                InputConstants.Type.KEYBOARD, unbound, category));
        //#endif
    }
}
