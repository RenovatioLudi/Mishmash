package gtnhqol.hodgepodge.client;

import gtnhqol.hodgepodge.Hodgepodge;
import gtnhqol.hodgepodge.logic.FastPlace;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class FastPlaceClient {

    private static final FastPlace RULE = new FastPlace();

    private FastPlaceClient() {
    }

    /** Run at the start of each client tick, before the game counts down the use delay. Returns the delay to keep. */
    public static int tick(Minecraft minecraft, int delay) {
        handleKey();
        if (!Hodgepodge.settings.fastBlockPlacing) return delay;
        LocalPlayer player = minecraft.player;
        if (player == null || player.isUsingItem()) return delay;
        if (!(minecraft.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return delay;

        ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) held = player.getOffhandItem();
        if (!(held.getItem() instanceof BlockItem)) return delay;

        BlockPos pos = hit.getBlockPos();
        Direction face = hit.getDirection();
        return RULE.beforeCountdown(delay, pos.getX(), pos.getY(), pos.getZ(),
                face.getStepX(), face.getStepY(), face.getStepZ());
    }

    private static void handleKey() {
        if (Hodgepodge.fastPlaceKey == null) return;
        while (Hodgepodge.fastPlaceKey.consumeClick()) {
            boolean on = !Hodgepodge.settings.fastBlockPlacing;
            Hodgepodge.settings.setFastBlockPlacing(on);
            ClientCompat.overlayMessage(
                    Component.translatable(on ? "key.fastBlockPlacing.enabled" : "key.fastBlockPlacing.disabled"), 40);
        }
    }
}
