package com.slapcook;

import com.slapcook.config.SlapCookConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

/**
 * Server-side cooking logic for slapping fire or punching lava with raw food.
 */
public final class SlapCookLogic {

    private static final List<RecipeType<? extends AbstractCookingRecipe>> COOKING_RECIPE_TYPES = List.of(
            RecipeType.SMOKING,
            RecipeType.CAMPFIRE_COOKING,
            RecipeType.SMELTING
    );

    private SlapCookLogic() {
    }

    /**
     * Tracks consecutive fire extinguishes and cooks one item from the player's main hand
     * after reaching {@link SlapCookConfig#getHitsRequired()} hits.
     */
    public static void onFireExtinguished(
            ServerLevel level,
            ServerPlayer player,
            BlockPos firePos,
            LavaSlapTracker<Item> tracker
    ) {
        if (level.isClientSide() || player.isSpectator()) {
            return;
        }

        ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) {
            return;
        }

        ItemStack cooked = resolveCookedFood(level, held);
        if (cooked.isEmpty()) {
            return;
        }

        LavaSlapTracker.HitResult hitResult = tracker.recordHit(
                held.getItem(),
                level.getGameTime(),
                SlapCookConfig.getHitsRequired()
        );

        double px = firePos.getX() + 0.5;
        double py = firePos.getY() + 0.35;
        double pz = firePos.getZ() + 0.5;

        if (hitResult.status() == LavaSlapTracker.Status.PROGRESS) {
            level.sendParticles(ParticleTypes.SMOKE, px, py, pz, 4, 0.15, 0.15, 0.15, 0.02);
            level.sendParticles(ParticleTypes.FLAME, px, py, pz, 2, 0.12, 0.12, 0.12, 0.01);
            level.playSound((Entity) null, firePos, SoundEvents.GENERIC_BURN, SoundSource.PLAYERS,
                    0.3F, 1.1F + hitResult.hitCount() * 0.2F);
        } else if (hitResult.status() == LavaSlapTracker.Status.COOKED) {
            giveCookedItem(player, held, cooked);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, px, py, pz, 4, 0.2, 0.2, 0.2, 0.02);
            level.sendParticles(ParticleTypes.SMOKE, px, py, pz, 8, 0.25, 0.25, 0.25, 0.03);
            level.sendParticles(ParticleTypes.FLAME, px, py, pz, 4, 0.2, 0.2, 0.2, 0.02);
            level.playSound((Entity) null, firePos, SoundEvents.GENERIC_BURN, SoundSource.PLAYERS, 0.5F, 0.95F);
        }
    }

    /**
     * Handles a player arm swing, progressing or completing lava-slap cooking when aiming at lava.
     */
    public static void onPlayerPunch(ServerLevel level, ServerPlayer player, LavaSlapTracker<Item> tracker) {
        SlapCookGameModeAccess gameModeAccess = (SlapCookGameModeAccess) player.gameMode;
        if (gameModeAccess.slapcook$consumeMiningHoldSwing()) {
            return;
        }
        if (level.isClientSide() || player.isSpectator()) {
            return;
        }

        long gameTime = level.getGameTime();
        long lastFireTick = gameModeAccess.slapcook$getLastFireExtinguishTick();
        if (lastFireTick != Long.MIN_VALUE && gameTime - lastFireTick <= 1L) {
            return;
        }

        ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) {
            return;
        }

        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getLookAngle().scale(player.blockInteractionRange()));
        BlockHitResult hit = level.clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.ANY, player));
        if (hit.getType() != HitResult.Type.BLOCK) {
            return;
        }

        BlockPos hitPos = hit.getBlockPos();
        boolean isLava = level.getFluidState(hitPos).is(FluidTags.LAVA)
                || level.getBlockState(hitPos).is(Blocks.LAVA_CAULDRON);
        if (!isLava) {
            return;
        }

        ItemStack cooked = resolveCookedFood(level, held);
        if (cooked.isEmpty()) {
            return;
        }

        LavaSlapTracker.HitResult hitResult = tracker.recordHit(
                held.getItem(),
                gameTime,
                SlapCookConfig.getHitsRequired()
        );
        Vec3 loc = hit.getLocation();
        BlockPos soundPos = BlockPos.containing(loc);

        if (hitResult.status() == LavaSlapTracker.Status.PROGRESS) {
            level.sendParticles(ParticleTypes.SMOKE, loc.x, loc.y + 0.1, loc.z, 4, 0.15, 0.1, 0.15, 0.02);
            level.sendParticles(ParticleTypes.FLAME, loc.x, loc.y + 0.1, loc.z, 2, 0.12, 0.08, 0.12, 0.01);
            level.playSound((Entity) null, soundPos, SoundEvents.LAVA_EXTINGUISH, SoundSource.PLAYERS,
                    0.35F, 1.2F + hitResult.hitCount() * 0.25F);
        } else if (hitResult.status() == LavaSlapTracker.Status.COOKED) {
            giveCookedItem(player, held, cooked);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, loc.x, loc.y + 0.15, loc.z, 4, 0.2, 0.12, 0.2, 0.02);
            level.sendParticles(ParticleTypes.SMOKE, loc.x, loc.y + 0.15, loc.z, 8, 0.25, 0.15, 0.25, 0.03);
            level.sendParticles(ParticleTypes.FLAME, loc.x, loc.y + 0.15, loc.z, 5, 0.2, 0.12, 0.2, 0.02);
            level.playSound((Entity) null, soundPos, SoundEvents.LAVA_EXTINGUISH, SoundSource.PLAYERS, 0.6F, 0.95F);
        }
    }

    /**
     * Resolves a cooked food output for {@code rawStack} by checking smoking, campfire cooking,
     * and smelting recipes in priority order.
     */
    public static ItemStack resolveCookedFood(ServerLevel level, ItemStack rawStack) {
        if (rawStack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        SingleRecipeInput input = new SingleRecipeInput(rawStack);
        for (RecipeType<? extends AbstractCookingRecipe> recipeType : COOKING_RECIPE_TYPES) {
            ItemStack cooked = findCookingResult(level, recipeType, input, rawStack);
            if (!cooked.isEmpty()) {
                return cooked;
            }
        }
        return ItemStack.EMPTY;
    }

    private static <T extends AbstractCookingRecipe> ItemStack findCookingResult(
            ServerLevel level,
            RecipeType<T> recipeType,
            SingleRecipeInput input,
            ItemStack rawStack
    ) {
        Optional<RecipeHolder<T>> holder = level.recipeAccess().getRecipeFor(recipeType, input, level);
        if (holder.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack result = holder.get().value().assemble(input);
        if (result.isEmpty() || result.getCount() <= 0) {
            return ItemStack.EMPTY;
        }
        if (!isCookableFoodOutput(result) || ItemStack.isSameItem(rawStack, result)) {
            return ItemStack.EMPTY;
        }
        return result;
    }

    private static boolean isCookableFoodOutput(ItemStack stack) {
        return stack.has(DataComponents.FOOD);
    }

    private static void giveCookedItem(ServerPlayer player, ItemStack rawStack, ItemStack cookedStack) {
        if (!player.getAbilities().instabuild) {
            if (rawStack.getCount() == 1) {
                player.setItemInHand(InteractionHand.MAIN_HAND, cookedStack);
                return;
            }
            rawStack.shrink(1);
        }
        if (!player.getInventory().add(cookedStack)) {
            player.drop(cookedStack, false, Prediction.SERVER_ONLY);
        }
    }
}
