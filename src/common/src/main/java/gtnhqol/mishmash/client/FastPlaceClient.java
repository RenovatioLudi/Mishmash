package gtnhqol.mishmash.client;

import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.logic.FastPlace;
import net.minecraft.client.Minecraft;
//#if <=1.21.1
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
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
    /** The last "enabled" or "disabled", and the client ticks it still shows for. */
    private static Component message;
    private static int messageTicks;

    private FastPlaceClient() {
    }

    /** Run at the start of each client tick, before the game counts down the use delay. Returns the delay to keep. */
    public static int tick(Minecraft minecraft, int delay) {
        if (messageTicks > 0) messageTicks--;
        handleKey();
        if (!Mishmash.settings.fastBlockPlacing) return delay;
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
        if (Keys.fastPlace == null) return;
        while (Keys.fastPlace.consumeClick()) {
            boolean on = !Mishmash.settings.fastBlockPlacing;
            Mishmash.settings.setFastBlockPlacing(on);
            message = Component.translatable(on ? "key.fastBlockPlacing.enabled" : "key.fastBlockPlacing.disabled");
            messageTicks = 40;
        }
    }

    /** The message above the hotbar: no shadow and no fading, so not the game's own action bar. */
    //#if <=1.21.1
    public static void drawMessage(GuiGraphics graphics) {
    //#else
    public static void drawMessage(GuiGraphicsExtractor graphics) {
    //#endif
        Minecraft minecraft = Minecraft.getInstance();
        //#if <=26.1.2
        boolean hidden = minecraft.options.hideGui;
        //#else
        boolean hidden = minecraft.gui.hud.isHidden();
        //#endif
        if (messageTicks <= 0 || hidden) return;
        int x = (graphics.guiWidth() - minecraft.font.width(message)) / 2;
        //#if <=1.21.1
        graphics.drawString(minecraft.font, message, x, graphics.guiHeight() - 70, 0xFFFFFFFF, false);
        //#else
        graphics.text(minecraft.font, message, x, graphics.guiHeight() - 70, 0xFFFFFFFF, false);
        //#endif
    }
}
