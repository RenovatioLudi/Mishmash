package gtnhqol.hodgepodge.forge;

import com.mojang.blaze3d.platform.InputConstants;
import gtnhqol.hodgepodge.Hodgepodge;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.IExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;

/** The Forge 1.20.1 entry point. Client-only: on a dedicated server it does nothing. */
@Mod(Hodgepodge.MODID)
public final class ForgeEntry {

    public ForgeEntry() {
        // a server without the mod is not marked incompatible, and the other way round
        ModLoadingContext.get().registerExtensionPoint(IExtensionPoint.DisplayTest.class,
                () -> new IExtensionPoint.DisplayTest(() -> IExtensionPoint.DisplayTest.IGNORESERVERONLY,
                        (remote, isServer) -> true));
        if (FMLEnvironment.dist != Dist.CLIENT) return;
        Client.init(FMLJavaModLoadingContext.get().getModEventBus());
    }

    /** Kept in its own class so a server never loads the client classes it names. */
    private static final class Client {
        static void init(IEventBus modBus) {
            Hodgepodge.init(FMLPaths.CONFIGDIR.get());
            // no default key, as in GT New Horizons
            Hodgepodge.fastPlaceKey = new KeyMapping(Hodgepodge.KEY_FAST_PLACE, KeyConflictContext.IN_GAME,
                    InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), Hodgepodge.CATEGORY);
            modBus.addListener((RegisterKeyMappingsEvent e) -> e.register(Hodgepodge.fastPlaceKey));
        }
    }
}
