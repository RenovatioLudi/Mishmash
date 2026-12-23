package gtnhqol.mishmash.fabric;

import com.mojang.blaze3d.platform.InputConstants;
import gtnhqol.mishmash.pickup.Packets;
import gtnhqol.mishmash.pickup.PickupCommand;
import gtnhqol.mishmash.pickup.PickupServer;
import gtnhqol.mishmash.pickup.client.PickupClient;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//#if <=1.21.1
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
//#else
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//#endif
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
//#if >=1.21.1
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
//#endif
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
//#if <=1.20.1
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
//#endif
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
//#if <=1.20.1
import net.minecraft.network.FriendlyByteBuf;
//#endif

/** Pickup into inventory on Fabric. */
final class FabricPickup {

    private FabricPickup() {
    }

    static void server() {
        PickupServer.init(FabricLoader.getInstance().getConfigDir());
        ServerLifecycleEvents.SERVER_STARTING.register(server -> PickupServer.start());
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> PickupServer.stop());
        CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) ->
                PickupCommand.register(dispatcher));

        //#if >=26.1.2
        PayloadTypeRegistry.serverboundPlay().register(Packets.SetPreference.TYPE, Packets.SetPreference.CODEC);
        //#elif >=1.21.1
        PayloadTypeRegistry.playC2S().register(Packets.SetPreference.TYPE, Packets.SetPreference.CODEC);
        //#endif

        //#if >=1.21.1
        ServerPlayNetworking.registerGlobalReceiver(Packets.SetPreference.TYPE, (payload, context) ->
                PickupServer.preference(context.player(), payload.mode(), payload.enabled()));
        //#else
        ServerPlayNetworking.registerGlobalReceiver(Packets.SetPreference.ID, (server, player, handler, buf, sender) -> {
            Packets.SetPreference packet = Packets.SetPreference.read(buf); // before the buffer is released
            server.execute(() -> PickupServer.preference(player, packet.mode(), packet.enabled()));
        });
        //#endif
    }

    //#if <=1.21.1
    static void client(String category) {
    //#else
    static void client(KeyMapping.Category category) {
    //#endif
        // Unbound by default, as in GTNH.
        //#if <=1.21.1
        PickupClient.toggle = KeyBindingHelper.registerKeyBinding(new KeyMapping(PickupClient.KEY_TOGGLE,
                InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), category));
        //#elif <=26.2
        PickupClient.toggle = KeyMappingHelper.registerKeyMapping(new KeyMapping(PickupClient.KEY_TOGGLE,
                InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), category));
        //#else
        PickupClient.toggle = KeyMappingHelper.registerKeyMapping(new KeyMapping(PickupClient.KEY_TOGGLE,
                InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), category));
        //#endif

        //#if >=1.21.1
        PickupClient.serverHasChannel = () -> ClientPlayNetworking.canSend(Packets.SetPreference.TYPE);
        PickupClient.toServer = ClientPlayNetworking::send;
        //#else
        PickupClient.serverHasChannel = () -> ClientPlayNetworking.canSend(Packets.SetPreference.ID);
        PickupClient.toServer = packet -> {
            FriendlyByteBuf buf = PacketByteBufs.create();
            packet.write(buf);
            ClientPlayNetworking.send(Packets.SetPreference.ID, buf);
        };
        //#endif

        ClientTickEvents.END_CLIENT_TICK.register(PickupClient::tick);
    }
}
