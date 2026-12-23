package gtnhqol.mishmash.fabric;

import gtnhqol.mishmash.Mishmash;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

/** The Fabric entry point on both sides (fabric.mod.json, "main"). It runs before the client one. */
public final class FabricEntry implements ModInitializer {

    @Override
    public void onInitialize() {
        Mishmash.init(FabricLoader.getInstance().getConfigDir());
        Mishmash.load("pickup into inventory", () -> FabricPickup.server());
    }
}
