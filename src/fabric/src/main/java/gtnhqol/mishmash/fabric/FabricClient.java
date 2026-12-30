package gtnhqol.mishmash.fabric;

import com.mojang.blaze3d.platform.InputConstants;
import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.client.FastPlaceClient;
import gtnhqol.mishmash.client.Keys;
import gtnhqol.mishmash.effects.client.StatusList;
import gtnhqol.mishmash.waypoints.client.ChatWaypoints;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
//#if <=1.21.1
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
//#else
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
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
        Mishmash.load("status effect list", FabricClient::statusList);
        Mishmash.load("fast placing message", FabricClient::fastPlaceMessage);
        Mishmash.load("waypoints from chat", () -> {
            FabricLoader loader = FabricLoader.getInstance();
            ChatWaypoints.xaero = loader.isModLoaded("xaerominimap") || loader.isModLoaded("xaerominimapfair");
            ChatWaypoints.journeyMap = loader.isModLoaded("journeymap");
        });
    }

    private static void statusList() {
        FabricLoader loader = FabricLoader.getInstance();
        StatusList.otherHud = loader.isModLoaded("dashboard") || loader.isModLoaded("ingameinfoxml");
        //#if <=1.21.1
        HudRenderCallback.EVENT.register((graphics, delta) -> StatusList.draw(graphics));
        //#elif <=26.3
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(Mishmash.MODID, "status_list"),
                (graphics, delta) -> StatusList.draw(graphics));
        //#else
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(Mishmash.MODID, "status_list"), StatusList::draw);
        //#endif
    }

    private static void fastPlaceMessage() {
        //#if <=1.21.1
        HudRenderCallback.EVENT.register((graphics, delta) -> FastPlaceClient.drawMessage(graphics));
        //#elif <=26.3
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(Mishmash.MODID, "fast_place_message"),
                (graphics, delta) -> FastPlaceClient.drawMessage(graphics));
        //#else
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(Mishmash.MODID, "fast_place_message"),
                FastPlaceClient::drawMessage);
        //#endif
    }
}
