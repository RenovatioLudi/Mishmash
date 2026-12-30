package gtnhqol.mishmash.neoforge;

import com.mojang.blaze3d.platform.InputConstants;
import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.client.FastPlaceClient;
import gtnhqol.mishmash.client.Keys;
import gtnhqol.mishmash.client.ConfigScreen;
import gtnhqol.mishmash.effects.client.StatusList;
import gtnhqol.mishmash.waypoints.client.ChatWaypoints;
import net.neoforged.fml.ModList;
//#if 1.21.1
import net.minecraft.resources.ResourceLocation;
//#endif
import net.minecraft.client.KeyMapping;
//#if >=26.1.2
import net.minecraft.resources.Identifier;
//#endif
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
//#if <=26.3
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
//#else
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
//#endif
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
//#if <=26.3
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
//#else
import net.neoforged.neoforge.client.event.RenderHudLayerEvent;
//#endif
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
//#if <=26.3
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
//#else
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
//#endif
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;

/** The client half of the NeoForge entry point; {@link NeoForgeEntry} is the other. */
@Mod(value = Mishmash.MODID, dist = Dist.CLIENT)
public final class NeoForgeClient {

    public NeoForgeClient(IEventBus modBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new ConfigScreen(parent));
        // no default key, as in GT New Horizons
        int unbound = InputConstants.UNKNOWN.getValue();
        //#if <=1.21.1
        String category = Keys.CATEGORY;
        //#else
        KeyMapping.Category category =
                new KeyMapping.Category(Identifier.fromNamespaceAndPath(Mishmash.MODID, "main"));
        //#endif
        //#if <=26.2
        Keys.fastPlace = new KeyMapping(Keys.FAST_PLACE, KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM, unbound, category);
        //#else
        Keys.fastPlace = new KeyMapping(Keys.FAST_PLACE, KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYBOARD, unbound, category);
        //#endif

        //#if <=1.21.1
        modBus.addListener((RegisterKeyMappingsEvent e) -> e.register(Keys.fastPlace));
        //#else
        modBus.addListener((RegisterKeyMappingsEvent e) -> {
            e.registerCategory(category);
            e.register(Keys.fastPlace);
        });
        //#endif
        Mishmash.load("pickup into inventory", () -> NeoForgePickup.client(modBus, category));
        Mishmash.load("status effect list", () -> statusList(modBus));
        Mishmash.load("fast placing message", () -> fastPlaceMessage(modBus));
        Mishmash.load("waypoints from chat", () -> {
            ChatWaypoints.xaero = ModList.get().isLoaded("xaerominimap") || ModList.get().isLoaded("xaerominimapfair");
            ChatWaypoints.journeyMap = ModList.get().isLoaded("journeymap");
        });
    }

    private static void statusList(IEventBus modBus) {
        StatusList.otherHud = ModList.get().isLoaded("dashboard") || ModList.get().isLoaded("ingameinfoxml");
        StatusList.shownByGame = effect -> IClientMobEffectExtensions.of(effect).isVisibleInGui(effect);
        //#if 1.21.1
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Mishmash.MODID, "status_list");
        //#else
        Identifier id = Identifier.fromNamespaceAndPath(Mishmash.MODID, "status_list");
        //#endif
        //#if <=26.3
        modBus.addListener((RegisterGuiLayersEvent e) -> e.registerAboveAll(id,
                (graphics, delta) -> StatusList.draw(graphics)));
        //#else
        // NeoForge renamed its GUI layers to HUD layers during the 26.4 betas
        modBus.addListener((RegisterHudLayersEvent e) -> e.registerAboveAll(id, StatusList::draw));
        //#endif
        // the whole layer of vanilla's icons, not only the method that draws it: NeoForge tells mods afterwards that
        // the layer was drawn, and Xaero's Minimap moves down on hearing that
        //#if <=26.3
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (RenderGuiLayerEvent.Pre e) -> {
            if (e.getName().equals(VanillaGuiLayers.EFFECTS) && StatusList.hidesVanillaIcons()) e.setCanceled(true);
        });
        //#else
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (RenderHudLayerEvent.Pre e) -> {
            if (e.getName().equals(VanillaHudLayers.EFFECTS) && StatusList.hidesVanillaIcons()) e.setCanceled(true);
        });
        //#endif
    }

    private static void fastPlaceMessage(IEventBus modBus) {
        //#if 1.21.1
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Mishmash.MODID, "fast_place_message");
        //#else
        Identifier id = Identifier.fromNamespaceAndPath(Mishmash.MODID, "fast_place_message");
        //#endif
        //#if <=26.3
        modBus.addListener((RegisterGuiLayersEvent e) -> e.registerAboveAll(id,
                (graphics, delta) -> FastPlaceClient.drawMessage(graphics)));
        //#else
        modBus.addListener((RegisterHudLayersEvent e) -> e.registerAboveAll(id, FastPlaceClient::drawMessage));
        //#endif
    }
}
