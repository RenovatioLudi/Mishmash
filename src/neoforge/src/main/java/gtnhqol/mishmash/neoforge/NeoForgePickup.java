package gtnhqol.mishmash.neoforge;

import com.mojang.blaze3d.platform.InputConstants;
import gtnhqol.mishmash.pickup.Packets;
import gtnhqol.mishmash.pickup.PickupCommand;
import gtnhqol.mishmash.pickup.PickupServer;
import gtnhqol.mishmash.pickup.client.PickupClient;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
//#if >=26.1.2
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
//#else
import net.neoforged.neoforge.network.PacketDistributor;
//#endif
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Pickup into inventory on NeoForge. The packet is optional, so neither side refuses the other. */
final class NeoForgePickup {

    private NeoForgePickup() {
    }

    static void server(IEventBus modBus) {
        PickupServer.init(FMLPaths.CONFIGDIR.get());
        modBus.addListener((RegisterPayloadHandlersEvent event) -> event.registrar("1").optional()
                .playToServer(Packets.SetPreference.TYPE, Packets.SetPreference.CODEC, (payload, context) -> {
                    if (context.player() instanceof ServerPlayer player) {
                        PickupServer.preference(player, payload.mode(), payload.enabled());
                    }
                }));
        NeoForge.EVENT_BUS.addListener((ServerStartingEvent event) -> PickupServer.start());
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> PickupServer.stop());
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> PickupCommand.register(event.getDispatcher()));
    }

    //#if <=1.21.1
    static void client(IEventBus modBus, String category) {
    //#else
    static void client(IEventBus modBus, KeyMapping.Category category) {
    //#endif
        // Unbound by default, as in GTNH.
        //#if <=26.2
        PickupClient.toggle = new KeyMapping(PickupClient.KEY_TOGGLE, KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), category);
        //#else
        PickupClient.toggle = new KeyMapping(PickupClient.KEY_TOGGLE, KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), category);
        //#endif
        modBus.addListener((RegisterKeyMappingsEvent event) -> event.register(PickupClient.toggle));

        PickupClient.serverHasChannel = () -> {
            var connection = Minecraft.getInstance().getConnection();
            //#if >=26.1.2
            return connection != null && connection.hasChannel(Packets.SetPreference.TYPE);
            //#else
            return connection != null && connection.hasChannel(Packets.SetPreference.TYPE.id());
            //#endif
        };
        //#if >=26.1.2
        PickupClient.toServer = ClientPacketDistributor::sendToServer;
        //#else
        PickupClient.toServer = PacketDistributor::sendToServer;
        //#endif

        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> PickupClient.tick(Minecraft.getInstance()));
    }
}
