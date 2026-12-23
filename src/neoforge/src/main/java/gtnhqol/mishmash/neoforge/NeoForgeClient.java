package gtnhqol.mishmash.neoforge;

import com.mojang.blaze3d.platform.InputConstants;
import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.client.ConfigScreen;
import net.minecraft.client.KeyMapping;
//#if >=26.1.2
import net.minecraft.resources.Identifier;
//#endif
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.settings.KeyConflictContext;

/** The NeoForge entry point: a client-only mod (it does nothing on a dedicated server). */
@Mod(value = Mishmash.MODID, dist = Dist.CLIENT)
public final class NeoForgeClient {

    public NeoForgeClient(IEventBus modBus, ModContainer container) {
        Mishmash.init(FMLPaths.CONFIGDIR.get());
        container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new ConfigScreen(parent));
        // no default key, as in GT New Horizons
        int unbound = InputConstants.UNKNOWN.getValue();
        //#if <=1.21.1
        String category = Mishmash.CATEGORY;
        //#else
        KeyMapping.Category category =
                new KeyMapping.Category(Identifier.fromNamespaceAndPath(Mishmash.MODID, "main"));
        //#endif
        //#if <=26.2
        Mishmash.fastPlaceKey = new KeyMapping(Mishmash.KEY_FAST_PLACE, KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM, unbound, category);
        //#else
        Mishmash.fastPlaceKey = new KeyMapping(Mishmash.KEY_FAST_PLACE, KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYBOARD, unbound, category);
        //#endif

        //#if <=1.21.1
        modBus.addListener((RegisterKeyMappingsEvent e) -> e.register(Mishmash.fastPlaceKey));
        //#else
        modBus.addListener((RegisterKeyMappingsEvent e) -> {
            e.registerCategory(category);
            e.register(Mishmash.fastPlaceKey);
        });
        //#endif
    }
}
