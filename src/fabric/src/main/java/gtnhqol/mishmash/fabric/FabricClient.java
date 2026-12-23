package gtnhqol.mishmash.fabric;

import com.mojang.blaze3d.platform.InputConstants;
import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.client.Keys;
//#if <=26.3
import gtnhqol.mishmash.f3.F3;
import net.fabricmc.loader.api.FabricLoader;
//#endif
//#if <=1.21.1
import gtnhqol.mishmash.f3.legacy.LegacyF3;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
//#endif
//#if 1.20.1
import gtnhqol.mishmash.menublur.MenuBlur;
//#endif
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
        //#if <=26.3
        Mishmash.load("the F3 panels", () -> F3.init(FabricLoader.getInstance().isModLoaded("f3backport")));
        //#endif
        //#if <=1.21.1
        Mishmash.load("the F3 entries shown with F3 closed", () ->
                HudRenderCallback.EVENT.register((graphics, delta) -> LegacyF3.drawAlwaysOn(graphics, 0F)));
        //#endif
        //#if 1.20.1
        Mishmash.load("menu blur", () -> MenuBlur.init(FabricLoader.getInstance().isModLoaded("blur")));
        //#endif
    }
}
