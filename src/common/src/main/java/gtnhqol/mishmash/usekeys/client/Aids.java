package gtnhqol.mishmash.usekeys.client;

import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.Settings;
import gtnhqol.mishmash.usekeys.UseKeys;
import gtnhqol.mishmash.usekeys.logic.Borrower;
import gtnhqol.mishmash.usekeys.logic.FoodChoice;
import gtnhqol.mishmash.usekeys.logic.PotionChoice;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Eating Aid, Potion Aid, Ender Pearl Aid and Torch Aid, as Zyin's HUD 1.3.7 had them on Minecraft 1.7.10. */
public final class Aids {

    /** Ticks a use may run past its own duration before it is let go (a server that never answers). */
    private static final int USE_TIMEOUT_EXTRA = 200;

    private final Minecraft mc;
    private final GameHost host;
    private final Borrower borrower;
    private final boolean[] keyWasDown = new boolean[4];
    private boolean useWasDown;
    private ClientPacketListener connection;

    public Aids(Minecraft mc) {
        this.mc = mc;
        this.host = new GameHost(mc);
        this.borrower = new Borrower(host);
    }

    /** Read each time, so that the config screen applies at once. */
    private static Settings config() {
        return Mishmash.settings;
    }

    public boolean keepUsing() {
        return borrower.holdsUse() && !host.releasing;
    }

    public void tick() {
        // Every key is read every tick, so that no press is left over for later.
        boolean eat = pressed(UseKeys.eat, 0);
        boolean drink = pressed(UseKeys.drink, 1);
        boolean pearl = pressed(UseKeys.pearl, 2);
        boolean torch = pressed(UseKeys.torch, 3);
        useWasDown = mc.options.keyUse.isDown();

        if (mc.player == null || mc.gameMode == null || mc.getConnection() != connection) {
            borrower.reset();
            connection = mc.getConnection();
            return;
        }
        if (mc.isPaused()) return; // a paused game must not run the timeouts down
        if (borrower.equipped() && !useWasDown) borrower.unequip();
        borrower.tick();

        if (GameHost.screen(mc) != null || mc.player.isSpectator() || !mc.player.isAlive()) return;
        if (eat) eat();
        else if (pearl) pearl();
        else if (drink) drink();
        else if (torch) placeTorch();
    }

    /** True once for each time the key goes down, however long it is held. */
    private boolean pressed(KeyMapping key, int index) {
        if (key == null) return false;
        boolean clicked = false;
        while (key.consumeClick()) clicked = true; // the game counts key repeats as clicks too
        // Only a click counts: a key still held when a screen closes is "down" again without having been pressed.
        boolean pressed = clicked && !keyWasDown[index];
        keyWasDown[index] = key.isDown();
        return pressed;
    }

    private void eat() {
        LocalPlayer player = mc.player;
        if (!config().eatingAid || lookingAtUsableBlock() || creative()) return;
        if (borrower.using() == Borrower.Use.EAT) { // a second press stops the meal
            borrower.finish();
            return;
        }
        boolean hungry = player.getFoodData().needsFood();
        if (!hungry && !config().usePvpSoup) return;
        if (usingOnTheirOwn() || !borrower.finish()) return;

        List<FoodChoice.Food> foods = new ArrayList<>();
        for (int slot : FoodChoice.scanOrder()) {
            FoodChoice.Food food = GameItems.food(slot, player.getInventory().getItem(slot));
            if (food != null) foods.add(food);
        }
        int slot = FoodChoice.choose(foods, player.getFoodData().getFoodLevel(), new FoodChoice.Options(
                config().basicEating, config().eatGoldenFood, config().eatRawFood, config().prioritizeFoodInHotbar,
                config().usePvpSoup));
        if (slot < 0) {
            notify("mishmash.usekeys.nofood");
            return;
        }
        ItemStack stack = player.getInventory().getItem(slot);
        if (onCooldown(stack)) return;
        if (config().usePvpSoup && stack.is(Items.MUSHROOM_STEW)) {
            if (player.getHealth() < 20 || hungry) {
                borrower.useOnce(Borrower.Use.SOUP, slot, host.selected(), swapDelay());
            }
        } else if (hungry) {
            borrower.startHeld(Borrower.Use.EAT, slot, swapDelay(), useDuration(stack) + USE_TIMEOUT_EXTRA);
        }
    }

    private void drink() {
        LocalPlayer player = mc.player;
        if (!config().potionAid || lookingAtUsableBlock()) return;
        if (borrower.using() == Borrower.Use.DRINK) {
            borrower.finish();
            return;
        }
        if (usingOnTheirOwn() || !borrower.finish()) return;

        List<PotionChoice.Potion> potions = new ArrayList<>();
        for (int slot : PotionChoice.scanOrder()) {
            PotionChoice.Effect effect = GameItems.drinkableEffect(player.getInventory().getItem(slot));
            if (effect != null) potions.add(new PotionChoice.Potion(slot, effect));
        }
        EnumSet<PotionChoice.Effect> active = GameItems.activeEffects(player);
        boolean injured = player.getHealth() < player.getMaxHealth();
        int slot = PotionChoice.choose(potions, active, player.isOnFire(), injured);
        if (slot < 0) {
            notify("mishmash.usekeys.nopotion");
            return;
        }
        ItemStack stack = player.getInventory().getItem(slot);
        if (onCooldown(stack)) return;
        borrower.startHeld(Borrower.Use.DRINK, slot, swapDelay(), useDuration(stack) + USE_TIMEOUT_EXTRA);
    }

    private void pearl() {
        LocalPlayer player = mc.player;
        if (!config().enderPearlAid) return;
        if (creative()) {
            notify("mishmash.usekeys.pearlcreative");
            return;
        }
        if (!borrower.finish()) return;

        int slot = find(Items.ENDER_PEARL);
        if (slot < 0) {
            ItemStack off = player.getOffhandItem();
            if (!off.is(Items.ENDER_PEARL)) notify("mishmash.usekeys.nopearl");
            else if (!onCooldown(off)) mc.gameMode.useItem(player, InteractionHand.OFF_HAND);
            return;
        }
        if (onCooldown(player.getInventory().getItem(slot))) return;
        // Changing the held item calls off a main hand use. Only forget it here: letting go would shoot a drawn bow
        // or throw a charged trident.
        if (usingOnTheirOwn() && player.getUsedItemHand() == InteractionHand.MAIN_HAND) player.stopUsingItem();
        // As in 1.7.10, a pearl from the main inventory goes through the first hotbar slot.
        borrower.useOnce(Borrower.Use.PEARL, slot, 0, swapDelay());
    }

    /** The Place Torch key (not bound at first): one torch on the block looked at, then everything back. */
    private void placeTorch() {
        LocalPlayer player = mc.player;
        if (!config().torchAid || mc.gameMode.isDestroying() || player.isHandsBusy()) return;
        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        if (lookingAtUsableBlock() && !player.isSecondaryUseActive()) return;
        if (usingOnTheirOwn() || !borrower.finish()) return;

        int slot = find(Items.TORCH);
        if (slot < 0 || !borrower.equip(Borrower.Use.TORCH, slot)) return;
        try {
            GameItems.placeHeld(mc, hit);
        } finally {
            borrower.unequip();
        }
    }

    /** Torch Aid: the use key was just pressed, and the game has not acted on it yet. */
    public void onStartUse() {
        LocalPlayer player = mc.player;
        boolean firstTick = !useWasDown;
        useWasDown = true; // the game repeats "use" while the key is held; only the press counts
        if (!firstTick || !config().torchAid || player == null || GameHost.screen(mc) != null || !borrower.idle()) return;
        if (mc.gameMode.isDestroying() || player.isHandsBusy() || player.isSpectator() || player.isUsingItem()) return;
        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;

        ItemStack held = player.getMainHandItem();
        if (!held.isEmpty() && !GameItems.isDiggingTool(held)) return;
        // A torch in the main hand would be used instead of a shield, food or block in the off hand.
        if (!GameItems.ignoresRightClick(player.getOffhandItem())) return;
        if (lookingAtUsableBlock() && !player.isSecondaryUseActive()) return;
        if (config().torchAidKeepsToolActions && GameItems.toolWouldAct(mc, held, hit)) return;

        int slot = find(Items.TORCH);
        if (slot >= 0) borrower.equip(Borrower.Use.TORCH, slot); // no torches: no message, as in 1.7.10
    }

    /** The first stack of an item on the hotbar, then in the main inventory; -1 when there is none. */
    private int find(Item item) {
        for (int slot = 0; slot < 36; slot++) {
            if (mc.player.getInventory().getItem(slot).is(item)) return slot;
        }
        return -1;
    }

    /** Eating, drinking or blocking that this mod did not start. */
    private boolean usingOnTheirOwn() {
        return mc.player.isUsingItem() && !borrower.holdsUse();
    }

    private boolean creative() {
        return mc.gameMode.getPlayerMode().isCreative();
    }

    private boolean lookingAtUsableBlock() {
        return mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
                && GameItems.isUsableBlock(mc.level.getBlockState(hit.getBlockPos()));
    }

    private boolean onCooldown(ItemStack stack) {
        //#if <=1.21.1
        return mc.player.getCooldowns().isOnCooldown(stack.getItem());
        //#else
        return mc.player.getCooldowns().isOnCooldown(stack);
        //#endif
    }

    private int useDuration(ItemStack stack) {
        //#if <=1.20.1
        return stack.getUseDuration();
        //#else
        return stack.getUseDuration(mc.player);
        //#endif
    }

    /** How long 1.7.10 waited before swapping back: 170 ms alone, 450 ms on a server. */
    private int swapDelay() {
        boolean alone = mc.hasSingleplayerServer() && !mc.getSingleplayerServer().isPublished();
        return alone ? 4 : 9;
    }

    private void notify(String key) {
        //#if <=1.21.1
        mc.player.displayClientMessage(Component.translatable(key), true);
        //#else
        mc.player.sendOverlayMessage(Component.translatable(key));
        //#endif
    }
}
