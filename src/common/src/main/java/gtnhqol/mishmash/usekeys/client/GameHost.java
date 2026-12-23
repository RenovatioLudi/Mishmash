package gtnhqol.mishmash.usekeys.client;

import gtnhqol.mishmash.usekeys.logic.Host;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
//#if >=1.21.1
import net.minecraft.core.component.DataComponents;
//#endif
import net.minecraft.core.registries.BuiltInRegistries;
//#if <=1.20.1
import net.minecraft.nbt.CompoundTag;
//#endif
import net.minecraft.world.InteractionHand;
//#if <=1.21.1
import net.minecraft.world.inventory.ClickType;
//#else
import net.minecraft.world.inventory.ContainerInput;
//#endif
import net.minecraft.world.item.ItemStack;

/** {@link Host} on the real client. Only called while there is a player. */
final class GameHost implements Host {

    private final Minecraft mc;
    /** Set while this mod itself lets go of an item, so that its own mixin does not stop it. */
    boolean releasing;

    GameHost(Minecraft mc) {
        this.mc = mc;
    }

    /** The open screen, or null in the world. */
    static Screen screen(Minecraft mc) {
        //#if <=26.1.2
        return mc.screen;
        //#else
        return mc.gui.screen();
        //#endif
    }

    @Override
    public boolean canClick() {
        LocalPlayer player = mc.player;
        return player.isAlive() && !player.isSpectator() && player.containerMenu == player.inventoryMenu
                && player.containerMenu.getCarried().isEmpty() && !(screen(mc) instanceof AbstractContainerScreen<?>);
    }

    @Override
    public int selected() {
        //#if <=1.21.1
        return mc.player.getInventory().selected;
        //#else
        return mc.player.getInventory().getSelectedSlot();
        //#endif
    }

    @Override
    public void select(int hotbar) {
        //#if <=1.21.1
        mc.player.getInventory().selected = hotbar;
        //#else
        mc.player.getInventory().setSelectedSlot(hotbar);
        //#endif
    }

    @Override
    public String itemAt(int slot) {
        ItemStack stack = mc.player.getInventory().getItem(slot);
        if (stack.isEmpty()) return "";
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        //#if <=1.20.1
        CompoundTag tag = stack.getTag();
        if (tag == null) tag = new CompoundTag(); // the same item with no tag or an unrelated one
        return id + "#" + Objects.hash(tag.get("Potion"), tag.get("CustomPotionEffects"), tag.get("display"),
                tag.get("Enchantments"), tag.get("StoredEnchantments"));
        //#else
        return id + "#" + Objects.hash(stack.get(DataComponents.POTION_CONTENTS), stack.get(DataComponents.CUSTOM_NAME),
                stack.get(DataComponents.ENCHANTMENTS), stack.get(DataComponents.STORED_ENCHANTMENTS));
        //#endif
    }

    @Override
    public void swap(int slot, int hotbar) {
        // Slots 9-35 have the same numbers in the player's own inventory menu.
        int menu = mc.player.inventoryMenu.containerId;
        //#if <=1.21.1
        mc.gameMode.handleInventoryMouseClick(menu, slot, hotbar, ClickType.SWAP, mc.player);
        //#else
        mc.gameMode.handleContainerInput(menu, slot, hotbar, ContainerInput.SWAP, mc.player);
        //#endif
    }

    @Override
    public boolean isUsing() {
        return mc.player.isUsingItem();
    }

    @Override
    public boolean isUsingOffHand() {
        return mc.player.isUsingItem() && mc.player.getUsedItemHand() == InteractionHand.OFF_HAND;
    }

    @Override
    public void useHeld() {
        mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
    }

    @Override
    public void stopUsing() {
        releasing = true;
        try {
            mc.gameMode.releaseUsingItem(mc.player);
        } finally {
            releasing = false;
        }
    }
}
