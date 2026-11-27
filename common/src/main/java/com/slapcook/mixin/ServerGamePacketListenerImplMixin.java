package com.slapcook.mixin;

import com.slapcook.LavaSlapTracker;
import com.slapcook.SlapCookLogic;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Listens for server-thread punch and attack packets on {@link ServerGamePacketListenerImpl}.
 */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {

    @Shadow
    public ServerPlayer player;

    @Unique
    private final LavaSlapTracker<Item> slapcook$lavaTracker = new LavaSlapTracker<>();

    @Unique
    private long slapcook$lastEntityAttackTick = Long.MIN_VALUE;

    @Inject(method = "handleAttack", at = @At("RETURN"))
    private void slapcook$onHandleAttack(CallbackInfo ci) {
        if (((Entity) this.player).level() instanceof ServerLevel serverLevel) {
            this.slapcook$lastEntityAttackTick = serverLevel.getGameTime();
        }
    }

    @Inject(method = "handlePunch", at = @At("TAIL"))
    private void slapcook$onHandlePunch(CallbackInfo ci) {
        if (((Entity) this.player).level() instanceof ServerLevel serverLevel) {
            if (this.slapcook$lastEntityAttackTick == Long.MIN_VALUE
                    || serverLevel.getGameTime() - this.slapcook$lastEntityAttackTick > 1L) {
                SlapCookLogic.onPlayerPunch(serverLevel, this.player, this.slapcook$lavaTracker);
            }
        }
    }
}
