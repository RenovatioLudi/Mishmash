package gtnhqol.mishmash.usekeys.client;

import gtnhqol.mishmash.usekeys.UseKeys;
import gtnhqol.mishmash.usekeys.logic.FoodChoice;
import gtnhqol.mishmash.usekeys.logic.PotionChoice;
//#if <=26.2
import gtnhqol.mishmash.usekeys.mixin.AxeItemAccessor;
import gtnhqol.mishmash.usekeys.mixin.ShovelItemAccessor;
//#endif
import java.util.EnumSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
//#if <=26.2
import net.minecraft.core.Direction;
//#else
import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
//#endif
//#if >=1.21.1
import net.minecraft.core.component.DataComponents;
//#endif
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
//#if <=26.2
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoneycombItem;
//#endif
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.PotionItem;
//#if <=26.2
import net.minecraft.world.item.ShovelItem;
//#endif
import net.minecraft.world.item.ThrowablePotionItem;
//#if <=1.20.1
import net.minecraft.world.item.alchemy.PotionUtils;
//#else
import net.minecraft.world.item.alchemy.PotionContents;
//#endif
import net.minecraft.world.level.block.AbstractBannerBlock;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.ConduitBlock;
import net.minecraft.world.level.block.SculkCatalystBlock;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.SculkShriekerBlock;
import net.minecraft.world.level.block.SpawnerBlock;
//#if >=1.21.1
import net.minecraft.world.level.block.TrialSpawnerBlock;
//#endif
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.level.block.CartographyTableBlock;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.GrindstoneBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.LoomBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.StonecutterBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
//#if <=26.2
import net.minecraft.world.level.block.WeatheringCopper;
//#endif
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
//#if >=26.3
import net.minecraft.util.RandomSource;
//#endif

/** What items and blocks are, to the aids. */
final class GameItems {

    private GameItems() {
    }

    /** The stack as food, or null when it is none. */
    static FoodChoice.Food food(int slot, ItemStack stack) {
        if (stack.isEmpty()) return null;
        //#if <=1.20.1
        FoodProperties food = stack.getItem().getFoodProperties();
        if (food == null) return null;
        int nutrition = food.getNutrition();
        float modifier = food.getSaturationModifier();
        //#else
        FoodProperties food = stack.get(DataComponents.FOOD);
        if (food == null) return null;
        int nutrition = food.nutrition();
        // Stored as points now: nutrition * modifier * 2. Rounded so that equal modifiers stay equal.
        float modifier = nutrition <= 0 ? 0 : Math.round(food.saturation() * 1000f / (2 * nutrition)) / 1000f;
        //#endif
        return new FoodChoice.Food(slot, nutrition, modifier, kind(stack));
    }

    private static FoodChoice.Kind kind(ItemStack stack) {
        if (stack.is(Items.MUSHROOM_STEW)) return FoodChoice.Kind.STEW;
        if (stack.is(Items.GOLDEN_CARROT) || stack.is(Items.GOLDEN_APPLE) || stack.is(Items.ENCHANTED_GOLDEN_APPLE)) {
            return FoodChoice.Kind.GOLDEN;
        }
        // The last two did not exist in 1.7.10. Each does something besides feeding, so it is a last resort too.
        if (stack.is(Items.ROTTEN_FLESH) || stack.is(Items.POISONOUS_POTATO) || stack.is(Items.SPIDER_EYE)
                || stack.is(Items.PUFFERFISH) || stack.is(Items.CHORUS_FRUIT) || stack.is(Items.SUSPICIOUS_STEW)) {
            return FoodChoice.Kind.HARMFUL;
        }
        if (stack.is(Items.CHICKEN) || stack.is(Items.PORKCHOP) || stack.is(Items.BEEF) || stack.is(Items.MUTTON)
                || stack.is(Items.RABBIT) || stack.is(Items.COD) || stack.is(Items.SALMON)
                || stack.is(Items.TROPICAL_FISH)) {
            return FoodChoice.Kind.RAW;
        }
        return FoodChoice.Kind.NORMAL;
    }

    /** The effect a drinkable (not splash or lingering) potion is chosen by: its first one. Null when not of use. */
    static PotionChoice.Effect drinkableEffect(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof PotionItem)
                || stack.getItem() instanceof ThrowablePotionItem) {
            return null;
        }
        //#if <=1.20.1
        for (MobEffectInstance effect : PotionUtils.getMobEffects(stack)) return effect(effect);
        //#else
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        if (contents == null) return null;
        for (MobEffectInstance effect : contents.getAllEffects()) return effect(effect);
        //#endif
        return null;
    }

    static EnumSet<PotionChoice.Effect> activeEffects(LocalPlayer player) {
        EnumSet<PotionChoice.Effect> active = EnumSet.noneOf(PotionChoice.Effect.class);
        for (MobEffectInstance instance : player.getActiveEffects()) {
            PotionChoice.Effect effect = effect(instance);
            if (effect != null) active.add(effect);
        }
        return active;
    }

    private static PotionChoice.Effect effect(MobEffectInstance instance) {
        Object effect = instance.getEffect();
        if (effect == MobEffects.FIRE_RESISTANCE) return PotionChoice.Effect.FIRE_RESISTANCE;
        if (effect == MobEffects.REGENERATION) return PotionChoice.Effect.REGENERATION;
        if (effect == MobEffects.INVISIBILITY) return PotionChoice.Effect.INVISIBILITY;
        //#if <=1.21.1
        if (effect == MobEffects.HEAL) return PotionChoice.Effect.HEAL;
        if (effect == MobEffects.MOVEMENT_SPEED) return PotionChoice.Effect.SPEED;
        if (effect == MobEffects.DAMAGE_BOOST) return PotionChoice.Effect.STRENGTH;
        //#else
        if (effect == MobEffects.INSTANT_HEALTH) return PotionChoice.Effect.HEAL;
        if (effect == MobEffects.SPEED) return PotionChoice.Effect.SPEED;
        if (effect == MobEffects.STRENGTH) return PotionChoice.Effect.STRENGTH;
        //#endif
        return null;
    }

    /** Whether a right click does nothing with this item: an empty hand, a totem, a map, arrows. */
    static boolean ignoresRightClick(ItemStack stack) {
        if (stack.isEmpty()) return true;
        //#if >1.21.1
        if (stack.has(DataComponents.EQUIPPABLE)) return false;
        //#endif
        //#if >=26.3
        if (stack.has(DataComponents.BLOCK_TRANSFORMER)) return false; // axes, shovels and hoes are plain items now
        //#endif
        Item item = stack.getItem();
        return stack.getUseAnimation().name().equals("NONE")
                && (item.getClass() == Item.class || item instanceof MapItem || item instanceof ArrowItem);
    }

    /** Pickaxes, axes and shovels: what 1.7.10 called a tool. */
    static boolean isDiggingTool(ItemStack stack) {
        return stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.AXES) || stack.is(ItemTags.SHOVELS);
    }

    /** Whether right clicking this block with this tool changes it: stripping, scraping, path making, dousing. */
    static boolean toolWouldAct(Minecraft mc, ItemStack tool, BlockHitResult hit) {
        BlockState state = mc.level.getBlockState(hit.getBlockPos());
        Block block = state.getBlock();
        // Forge and NeoForge let mods and data add to what tools do; their own module answers for that.
        if (UseKeys.loaderToolCheck != null && UseKeys.loaderToolCheck.test(state,
                new UseOnContext(mc.player, InteractionHand.MAIN_HAND, hit))) {
            return true;
        }
        if (tool.is(ItemTags.SHOVELS) && block instanceof CampfireBlock && state.getValue(CampfireBlock.LIT)) {
            return true;
        }
        //#if <=26.2
        try {
            if (tool.getItem() instanceof AxeItem) {
                return AxeItemAccessor.mishmash$strippables().containsKey(block)
                        || WeatheringCopper.getPrevious(block).isPresent()
                        || HoneycombItem.WAX_OFF_BY_BLOCK.get().containsKey(block);
            }
            if (tool.getItem() instanceof ShovelItem) {
                return hit.getDirection() != Direction.DOWN
                        && ShovelItemAccessor.mishmash$flattenables().containsKey(block)
                        && mc.level.getBlockState(hit.getBlockPos().above()).isAir();
            }
        } catch (AssertionError e) {
            return true; // an accessor did not apply, so there is no telling: leave the block to the tool
        }
        //#else
        // Since 26.3 what a tool does to blocks is data carried by the tool itself.
        Holder<BlockTransformer> transformer = tool.get(DataComponents.BLOCK_TRANSFORMER);
        if (transformer != null) {
            RandomSource random = RandomSource.create();
            for (BlockTransformer.BlockTransformData transform : transformer.value().transforms()) {
                if (!transform.disallowedFaces().contains(hit.getDirection()) && transform.blockStateProvider().value()
                        .getOptionalState(mc.level, random, hit.getBlockPos()) != null) {
                    return true;
                }
            }
        }
        //#endif
        return false;
    }

    /** Whether right clicking the block does something by itself. */
    static boolean isUsableBlock(BlockState state) {
        Block block = state.getBlock();
        return state.hasBlockEntity() && !holdsDataOnly(block) || block instanceof ButtonBlock || block instanceof LeverBlock
                || block instanceof DiodeBlock || block instanceof DoorBlock || block instanceof AnvilBlock
                || block instanceof BedBlock || block instanceof CakeBlock || block instanceof CandleCakeBlock
                || block instanceof FenceGateBlock || block instanceof TrapDoorBlock
                || block instanceof CraftingTableBlock || block instanceof GrindstoneBlock
                || block instanceof LoomBlock || block instanceof CartographyTableBlock
                || block instanceof StonecutterBlock || block instanceof NoteBlock || block instanceof FlowerPotBlock;
    }

    /** Blocks with a block entity that a right click with a torch does nothing to, so the torch goes on them. */
    private static boolean holdsDataOnly(Block block) {
        //#if >=1.21.1
        if (block instanceof TrialSpawnerBlock) return true;
        //#endif
        return block instanceof SpawnerBlock || block instanceof AbstractSkullBlock
                || block instanceof AbstractBannerBlock || block instanceof SculkSensorBlock
                || block instanceof SculkCatalystBlock || block instanceof SculkShriekerBlock
                || block instanceof BeehiveBlock || block instanceof ConduitBlock;
    }

    /** The game's own "use item on block" with the main hand. */
    static void placeHeld(Minecraft mc, BlockHitResult hit) {
        //#if >=26.3
        var animation = mc.player.getMainHandItem().getInteractAnimation(); // before the last torch is gone
        //#endif
        InteractionResult result = mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
        //#if <=1.21.1
        if (result.shouldSwing()) mc.player.swing(InteractionHand.MAIN_HAND);
        //#elif <=26.2
        if (result instanceof InteractionResult.Success success
                && success.swingSource() == InteractionResult.SwingSource.CLIENT) {
            mc.player.swing(InteractionHand.MAIN_HAND);
        }
        //#else
        if (result instanceof InteractionResult.Success success
                && success.swingSource() == InteractionResult.SwingSource.PREDICTED) {
            mc.player.swing(InteractionHand.MAIN_HAND, animation, false);
        }
        //#endif
    }
}
