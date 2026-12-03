package com.slapcook.mixin;

import com.slapcook.LavaSlapTracker;
import com.slapcook.SlapCookGameModeAccess;
import com.slapcook.SlapCookLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Hooks block breaking and fire extinguishing on {@link ServerPlayerGameMode}.
 */
@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeMixin implements SlapCookGameModeAccess {

    @Shadow
    protected ServerLevel level;

    @Shadow
    @Final
    protected ServerPlayer player;

    @Shadow
    private boolean isDestroyingBlock;

    @Unique
    private boolean slapcook$wasFireBlock;

    @Unique
    private boolean slapcook$consumedCurrentDestroySwing;

    @Unique
    private long slapcook$lastFireExtinguishTick = Long.MIN_VALUE;

    @Unique
    private final LavaSlapTracker<Item> slapcook$fireTracker = new LavaSlapTracker<>();

    @Inject(method = "handleBlockBreakAction", at = @At("HEAD"))
    private void slapcook$onHandleBlockBreakAction(
            BlockPos pos,
            ServerboundPlayerActionPacket.Action action,
            Direction direction,
            int maxY,
            int sequence,
            CallbackInfo ci
    ) {
        if (action == ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK
                || action == ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK
                || action == ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK) {
            this.slapcook$consumedCurrentDestroySwing = false;
        }
    }

    @Inject(method = "destroyBlock", at = @At("HEAD"))
    private void slapcook$onDestroyBlockHead(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        this.slapcook$wasFireBlock = this.level.getBlockState(pos).is(Blocks.FIRE);
    }

    @Inject(method = "destroyBlock", at = @At("RETURN"))
    private void slapcook$onDestroyBlockReturn(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        boolean wasFire = this.slapcook$wasFireBlock;
        this.slapcook$wasFireBlock = false;
        if (wasFire && cir.getReturnValueZ()) {
            this.slapcook$lastFireExtinguishTick = this.level.getGameTime();
            SlapCookLogic.onFireExtinguished(this.level, this.player, pos, this.slapcook$fireTracker);
        }
    }

    @Override
    public boolean slapcook$consumeMiningHoldSwing() {
        if (!this.isDestroyingBlock) {
            this.slapcook$consumedCurrentDestroySwing = false;
            return false;
        }
        if (!this.slapcook$consumedCurrentDestroySwing) {
            this.slapcook$consumedCurrentDestroySwing = true;
            return false;
        }
        return true;
    }

    @Override
    public long slapcook$getLastFireExtinguishTick() {
        return this.slapcook$lastFireExtinguishTick;
    }
}
