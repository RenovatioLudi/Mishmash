package gtnhqol.mishmash.forge;

import com.mojang.blaze3d.platform.InputConstants;
import gtnhqol.mishmash.client.Keys;
import gtnhqol.mishmash.pickup.Packets;
import gtnhqol.mishmash.pickup.client.PickupClient;
import io.netty.buffer.Unpooled;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.network.ICustomPacket;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.event.EventNetworkChannel;
import org.apache.commons.lang3.tuple.Pair;

/** The client half, in its own class so a dedicated server never loads client classes. */
final class ForgePickupClient {

    private ForgePickupClient() {
    }

    static void init(IEventBus modBus) {
        EventNetworkChannel channel = ForgePickup.channel;
        // Unbound by default, as in GTNH.
        PickupClient.toggle = new KeyMapping(PickupClient.KEY_TOGGLE, KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(),
                Keys.CATEGORY);
        modBus.addListener((RegisterKeyMappingsEvent e) -> e.register(PickupClient.toggle));
        PickupClient.serverHasChannel = () -> {
            ClientPacketListener connection = Minecraft.getInstance().getConnection();
            return connection != null && channel.isRemotePresent(connection.getConnection());
        };
        PickupClient.toServer = packet -> {
            ClientPacketListener connection = Minecraft.getInstance().getConnection();
            if (connection == null) return;
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
            packet.write(buf);
            ICustomPacket<Packet<?>> custom = NetworkDirection.PLAY_TO_SERVER
                    .buildPacket(Pair.of(buf, 0), Packets.SetPreference.ID);
            connection.send(custom.getThis());
        };
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> {
            if (e.phase == TickEvent.Phase.END) PickupClient.tick(Minecraft.getInstance());
        });
    }
}
