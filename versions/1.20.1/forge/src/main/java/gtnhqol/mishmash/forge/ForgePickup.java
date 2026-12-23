package gtnhqol.mishmash.forge;

import gtnhqol.mishmash.pickup.Packets;
import gtnhqol.mishmash.pickup.PickupCommand;
import gtnhqol.mishmash.pickup.PickupServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.event.EventNetworkChannel;

/** Pickup into inventory on Forge. Any remote version, and none, is accepted, so neither side refuses the other. */
final class ForgePickup {

    static EventNetworkChannel channel;

    private ForgePickup() {
    }

    static void server() {
        PickupServer.init(FMLPaths.CONFIGDIR.get());
        channel = NetworkRegistry.newEventChannel(Packets.SetPreference.ID, () -> "1", v -> true, v -> true);
        channel.addListener((NetworkEvent.ClientCustomPayloadEvent event) -> {
            NetworkEvent.Context context = event.getSource().get();
            context.setPacketHandled(true);
            ServerPlayer player = context.getSender();
            if (player == null) return;
            Packets.SetPreference packet = Packets.SetPreference.read(event.getPayload()); // before it is released
            context.enqueueWork(() -> PickupServer.preference(player, packet.mode(), packet.enabled()));
        });
        MinecraftForge.EVENT_BUS.addListener((ServerStartingEvent event) -> PickupServer.start());
        MinecraftForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> PickupServer.stop());
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent event) ->
                PickupCommand.register(event.getDispatcher()));
    }
}
