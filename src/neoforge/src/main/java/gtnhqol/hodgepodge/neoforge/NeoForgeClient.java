package gtnhqol.hodgepodge.neoforge;

import com.mojang.blaze3d.platform.InputConstants;
import gtnhqol.hodgepodge.Hodgepodge;
import net.minecraft.client.KeyMapping;
//#if >=26.1.2
import net.minecraft.resources.Identifier;
//#endif
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;

/** The NeoForge entry point: a client-only mod (it does nothing on a dedicated server). */
@Mod(value = Hodgepodge.MODID, dist = Dist.CLIENT)
public final class NeoForgeClient {

    public NeoForgeClient(IEventBus modBus) {
        Hodgepodge.init(FMLPaths.CONFIGDIR.get());
        // no default key, as in GT New Horizons
        int unbound = InputConstants.UNKNOWN.getValue();
        //#if <=1.21.1
        String category = Hodgepodge.CATEGORY;
        //#else
        KeyMapping.Category category =
                new KeyMapping.Category(Identifier.fromNamespaceAndPath(Hodgepodge.MODID, "main"));
        //#endif
        //#if <=26.2
        Hodgepodge.fastPlaceKey = new KeyMapping(Hodgepodge.KEY_FAST_PLACE, KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM, unbound, category);
        //#else
        Hodgepodge.fastPlaceKey = new KeyMapping(Hodgepodge.KEY_FAST_PLACE, KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYBOARD, unbound, category);
        //#endif

        //#if <=1.21.1
        modBus.addListener((RegisterKeyMappingsEvent e) -> e.register(Hodgepodge.fastPlaceKey));
        //#else
        modBus.addListener((RegisterKeyMappingsEvent e) -> {
            e.registerCategory(category);
            e.register(Hodgepodge.fastPlaceKey);
        });
        //#endif
    }
}
