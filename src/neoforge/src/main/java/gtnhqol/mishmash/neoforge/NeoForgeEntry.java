package gtnhqol.mishmash.neoforge;

import gtnhqol.mishmash.Mishmash;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;

/** The NeoForge entry point on both sides. */
@Mod(Mishmash.MODID)
public final class NeoForgeEntry {

    public NeoForgeEntry(IEventBus modBus) {
        Mishmash.init(FMLPaths.CONFIGDIR.get());
        Mishmash.load("pickup into inventory", () -> NeoForgePickup.server(modBus));
    }
}
