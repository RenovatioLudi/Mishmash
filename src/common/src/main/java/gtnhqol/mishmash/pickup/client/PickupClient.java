package gtnhqol.mishmash.pickup.client;

import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.pickup.Packets;
import java.util.function.BooleanSupplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/**
 * The client side: the key, and telling the server the player's preference. The client never steers an item itself.
 * Loader modules fill in {@link #toggle}, {@link #serverHasChannel} and {@link #toServer}.
 */
public final class PickupClient {

    public static final String KEY_TOGGLE = "key.mishmash.togglePickup";

    public interface Sender {
        void send(Packets.SetPreference packet);
    }

    public static KeyMapping toggle;
    public static BooleanSupplier serverHasChannel = () -> false;
    public static Sender toServer = packet -> { };

    private static Object connection;
    private static boolean offered;
    private static int waited;
    /** The preference was changed with no server to tell. */
    private static boolean pendingChange;

    private PickupClient() {
    }

    private static boolean connected(Minecraft mc) {
        return mc.getConnection() != null && serverHasChannel.getAsBoolean();
    }

    /** At the end of every client tick. */
    public static void tick(Minecraft mc) {
        Object now = mc.getConnection();
        if (now != connection) {
            connection = now;
            offered = false;
            waited = 0;
        }
        if (!offered && mc.player != null) {
            boolean there = connected(mc);
            if (there) send(pendingChange ? Packets.EXPLICIT : Packets.LOGIN, Mishmash.settings.pickupIntoInventory);
            // A server without the mod uses up a waiting change too, as in 1.7.10. Its channel list can take a
            // few ticks to arrive, so it gets ten seconds.
            if (there || ++waited >= 200) {
                offered = true;
                pendingChange = false;
            }
        }
        while (toggle != null && toggle.consumeClick()) {
            if (mc.player == null) continue;
            if (connected(mc)) {
                send(Packets.TOGGLE, false);
            } else {
                mc.player.sendSystemMessage(Component.literal("This server does not have Mishmash's pickup into inventory."));
            }
        }
    }

    /** The config screen changed {@code pickupIntoInventory}: an explicit choice, sent now or on the next join. */
    public static void enabledChanged(Minecraft mc) {
        if (mc.getConnection() == null) pendingChange = true;
        else if (serverHasChannel.getAsBoolean()) send(Packets.EXPLICIT, Mishmash.settings.pickupIntoInventory);
    }

    private static void send(int mode, boolean enabled) {
        toServer.send(new Packets.SetPreference(mode, enabled));
    }
}
