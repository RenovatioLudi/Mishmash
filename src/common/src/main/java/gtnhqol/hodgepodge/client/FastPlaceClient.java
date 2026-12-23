package gtnhqol.hodgepodge.client;

import gtnhqol.hodgepodge.Hodgepodge;
import gtnhqol.hodgepodge.logic.FastPlace;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
//#if >=1.21.1
import net.minecraft.core.component.DataComponents;
//#endif
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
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
        // carrots, berries and the like plant a block too, but holding use must go on eating them
        //#if 1.20.1
        if (held.getItem().isEdible()) return delay;
        //#else
        if (held.has(DataComponents.FOOD)) return delay;
        //#endif

        BlockPos pos = hit.getBlockPos();
        Direction face = hit.getDirection();
        int next = RULE.beforeCountdown(delay, pos.getX(), pos.getY(), pos.getZ(),
                face.getStepX(), face.getStepY(), face.getStepZ());
        // a composter takes one item after another on the same face, so the rule never adds a wait there
        return player.level().getBlockState(pos).is(Blocks.COMPOSTER) ? Math.min(delay, next) : next;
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
