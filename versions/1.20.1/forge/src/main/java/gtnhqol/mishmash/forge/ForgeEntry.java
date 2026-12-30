package gtnhqol.mishmash.forge;

import com.mojang.blaze3d.platform.InputConstants;
import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.client.FastPlaceClient;
import gtnhqol.mishmash.client.Keys;
import gtnhqol.mishmash.client.ConfigScreen;
import gtnhqol.mishmash.effects.client.StatusList;
import gtnhqol.mishmash.waypoints.client.ChatWaypoints;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.IExtensionPoint;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;

/** The Forge 1.20.1 entry point on both sides. */
@Mod(Mishmash.MODID)
public final class ForgeEntry {

    public ForgeEntry() {
        // a server without the mod is not marked incompatible, and the other way round
        ModLoadingContext.get().registerExtensionPoint(IExtensionPoint.DisplayTest.class,
                () -> new IExtensionPoint.DisplayTest(() -> IExtensionPoint.DisplayTest.IGNORESERVERONLY,
                        (remote, isServer) -> true));
        Mishmash.init(FMLPaths.CONFIGDIR.get());
        Mishmash.load("pickup into inventory", () -> ForgePickup.server());
        if (FMLEnvironment.dist == Dist.CLIENT) Client.init(FMLJavaModLoadingContext.get().getModEventBus());
    }

    /** Kept in its own class so a server never loads the client classes it names. */
    private static final class Client {
        static void init(IEventBus modBus) {
            // no default key, as in GT New Horizons
            Keys.fastPlace = new KeyMapping(Keys.FAST_PLACE, KeyConflictContext.IN_GAME,
                    InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), Keys.CATEGORY);
            modBus.addListener((RegisterKeyMappingsEvent e) -> e.register(Keys.fastPlace));
            ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                    () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> new ConfigScreen(parent)));
            Mishmash.load("pickup into inventory", () -> ForgePickupClient.init(modBus));
            Mishmash.load("status effect list", () -> statusList(modBus));
            Mishmash.load("fast placing message", () -> modBus.addListener(
                    (RegisterGuiOverlaysEvent e) -> e.registerAboveAll("fast_place_message",
                            (gui, graphics, partialTick, width, height) -> FastPlaceClient.drawMessage(graphics))));
            Mishmash.load("waypoints from chat", () -> {
                ChatWaypoints.xaero = ModList.get().isLoaded("xaerominimap")
                        || ModList.get().isLoaded("xaerominimapfair");
                ChatWaypoints.journeyMap = ModList.get().isLoaded("journeymap");
            });
        }

        private static void statusList(IEventBus modBus) {
            StatusList.otherHud = ModList.get().isLoaded("dashboard") || ModList.get().isLoaded("ingameinfoxml");
            StatusList.shownByGame = effect -> IClientMobEffectExtensions.of(effect).isVisibleInGui(effect);
            modBus.addListener((RegisterGuiOverlaysEvent e) -> e.registerAboveAll("status_list",
                    (gui, graphics, partialTick, width, height) -> StatusList.draw(graphics)));
            // the whole overlay of vanilla's icons, not only the method that draws it: Forge tells mods afterwards that
            // the overlay was drawn, and Xaero's Minimap moves down on hearing that
            MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (RenderGuiOverlayEvent.Pre e) -> {
                if (e.getOverlay().id().equals(VanillaGuiOverlay.POTION_ICONS.id()) && StatusList.hidesVanillaIcons()) {
                    e.setCanceled(true);
                }
            });
        }
    }
}
