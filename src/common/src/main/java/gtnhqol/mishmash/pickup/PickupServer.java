package gtnhqol.mishmash.pickup;

import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.Settings;
import gtnhqol.mishmash.pickup.Choices.Choice;
import java.nio.file.Path;
import java.util.Map;
import java.util.OptionalInt;
import java.util.WeakHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The server side: what applies to each player, and the slot their picked-up items go to. */
public final class PickupServer {

    private static final Choices CHOICES = new Choices();

    /** The preference each connection offered at login. Gone with the connection. */
    private static final Map<ServerGamePacketListenerImpl, Boolean> OFFERS = new WeakHashMap<>();

    // The server's settings, copied when it starts: nothing the host's client changes later moves them.
    private static volatile boolean enabled = true;
    private static volatile boolean locked;
    private static volatile boolean hotbarFallback = true;
    private static volatile boolean resync = true;

    private PickupServer() {
    }

    /** Once, as the mod loads, after the settings are read. */
    public static void init(Path configDir) {
        CHOICES.load(configDir);
    }

    public static void start() {
        Settings settings = Mishmash.settings;
        enabled = settings.pickupIntoInventory;
        locked = !settings.allowPlayerOverride;
        hotbarFallback = settings.allowHotbarWhenInventoryFull;
        resync = settings.resyncAfterPickup;
        synchronized (OFFERS) {
            OFFERS.clear();
        }
    }

    public static void stop() {
        CHOICES.flush();
        synchronized (OFFERS) {
            OFFERS.clear();
        }
    }

    // ---- where a new stack goes ----

    /** Called where the game has asked for the first empty slot for {@code stack}. */
    public static int slotFor(Inventory inventory, ItemStack stack, int vanillaSlot) {
        if (vanillaSlot < 0 || vanillaSlot >= Router.HOTBAR_SIZE) return vanillaSlot;
        if (!(inventory.player instanceof ServerPlayer player) || !isListed(player) || !isOn(player)) {
            return vanillaSlot;
        }
        int main = -1;
        for (int i = Router.HOTBAR_SIZE; i < Router.MAIN_END; i++) {
            if (inventory.getItem(i).isEmpty()) {
                main = i;
                break;
            }
        }
        //#if <=1.20.1
        boolean creative = player.getAbilities().instabuild;
        //#else
        boolean creative = player.hasInfiniteMaterials();
        //#endif
        int slot = Router.choose(vanillaSlot, main, GroundPickup.is(stack), creative, hotbarFallback);
        // A refused item (-1) stays on the ground, which the client never predicts otherwise.
        if (slot >= 0 && slot != vanillaSlot && resync) resend(player, vanillaSlot);
        return slot;
    }

    /**
     * The same for a stack going back from a screen (the crafting grid, the cursor). The game drops it when there is
     * no slot, so it can be refused like an item on the ground.
     */
    public static int slotForPutBack(Inventory inventory, ItemStack stack, int vanillaSlot) {
        if (GroundPickup.isClearingGrid()) return slotFor(inventory, stack, vanillaSlot);
        ItemStack previous = GroundPickup.begin(stack);
        try {
            int slot = slotFor(inventory, stack, vanillaSlot);
            if (slot < 0 && vanillaSlot >= 0 && resync && inventory.player instanceof ServerPlayer player) {
                resend(player, vanillaSlot);
            }
            return slot;
        } finally {
            GroundPickup.end(previous);
        }
    }

    /** A machine's fake player is not in the player list; its inventory is left as the machine expects it. */
    private static boolean isListed(ServerPlayer player) {
        //#if <=1.21.1
        MinecraftServer server = player.getServer();
        //#else
        MinecraftServer server = player.level().getServer();
        //#endif
        return server != null && server.getPlayerList().getPlayer(player.getUUID()) == player;
    }

    /**
     * The client may have put the item in the slot it was steered away from. Forget what the client is thought to
     * have there, so the next tick sends the real content again.
     */
    private static void resend(ServerPlayer player, int inventorySlot) {
        forget(player.containerMenu, player.getInventory(), inventorySlot);
        if (player.inventoryMenu != player.containerMenu) {
            forget(player.inventoryMenu, player.getInventory(), inventorySlot);
        }
    }

    private static void forget(AbstractContainerMenu menu, Inventory inventory, int inventorySlot) {
        OptionalInt slot = menu.findSlot(inventory, inventorySlot);
        // any stack the slot will not really hold
        if (slot.isPresent()) menu.setRemoteSlot(slot.getAsInt(), new ItemStack(Items.BARRIER, 63));
    }

    // ---- per player ----

    private static Choice choiceOf(ServerPlayer player) {
        Boolean offered;
        synchronized (OFFERS) {
            offered = OFFERS.get(player.connection);
        }
        return Policy.choice(CHOICES.get(player.getUUID()), offered);
    }

    public static boolean isOn(ServerPlayer player) {
        return Policy.effective(enabled, locked, choiceOf(player));
    }

    private static void reply(ServerPlayer player, String text) {
        player.sendSystemMessage(Component.literal(text));
    }

    private static String describe(ServerPlayer player) {
        return Policy.describe(isOn(player), locked, choiceOf(player));
    }

    /** {@code /pickupinv}; {@code argument} is null or the first word after it. */
    public static void command(ServerPlayer player, String argument) {
        if (argument == null) {
            reply(player, describe(player));
            return;
        }
        if (locked) {
            reply(player, "This server does not allow personal settings. " + describe(player));
            return;
        }
        Choice choice = Policy.parse(argument);
        if (choice == null) {
            reply(player, "Usage: /pickupinv [on|off|server]");
            return;
        }
        CHOICES.set(player.getUUID(), choice);
        reply(player, describe(player));
    }

    /** A {@link Packets.SetPreference} from this player's client. */
    public static void preference(ServerPlayer player, int mode, boolean value) {
        if (mode == Packets.LOGIN) {
            // a default for this connection only, never stored
            synchronized (OFFERS) {
                OFFERS.put(player.connection, value);
            }
        } else if (mode == Packets.EXPLICIT || mode == Packets.TOGGLE) {
            if (!locked) {
                boolean wanted = mode == Packets.EXPLICIT ? value : !isOn(player);
                CHOICES.set(player.getUUID(), wanted ? Choice.ON : Choice.OFF);
            }
            reply(player, describe(player));
        }
    }
}
