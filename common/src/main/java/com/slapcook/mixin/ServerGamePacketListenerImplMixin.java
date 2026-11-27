package com.slapcook.mixin;

import com.slapcook.LavaSlapTracker;
import com.slapcook.SlapCookLogic;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Listens for server-thread swing and interaction packets on {@link ServerGamePacketListenerImpl}.
 */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {

    @Shadow
    public ServerPlayer player;

    @Unique
    private final LavaSlapTracker<Item> slapcook$lavaTracker = new LavaSlapTracker<>();

    @Unique
    private long slapcook$lastNonAttackTick = Long.MIN_VALUE;

    @Inject(method = "handleAttack", at = @At("RETURN"))
    private void slapcook$onHandleAttack(ServerboundAttackPacket packet, CallbackInfo ci) {
        this.slapcook$recordNonAttackTick();
    }

    @Inject(method = "handleInteract", at = @At("RETURN"))
    private void slapcook$onHandleInteract(ServerboundInteractPacket packet, CallbackInfo ci) {
        this.slapcook$recordNonAttackTick();
    }

    @Inject(method = "handleUseItem", at = @At("RETURN"))
    private void slapcook$onHandleUseItem(ServerboundUseItemPacket packet, CallbackInfo ci) {
        this.slapcook$recordNonAttackTick();
    }

    @Inject(method = "handleUseItemOn", at = @At("RETURN"))
    private void slapcook$onHandleUseItemOn(ServerboundUseItemOnPacket packet, CallbackInfo ci) {
        this.slapcook$recordNonAttackTick();
    }

    @Inject(method = "handlePlayerAction", at = @At("RETURN"))
    private void slapcook$onHandlePlayerAction(ServerboundPlayerActionPacket packet, CallbackInfo ci) {
        ServerboundPlayerActionPacket.Action action = packet.getAction();
        if (action == ServerboundPlayerActionPacket.Action.DROP_ITEM
                || action == ServerboundPlayerActionPacket.Action.DROP_ALL_ITEMS) {
            this.slapcook$recordNonAttackTick();
        }
    }

    @Inject(method = "handleAnimate", at = @At("TAIL"))
    private void slapcook$onHandleAnimate(ServerboundSwingPacket packet, CallbackInfo ci) {
        if (packet.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        if (!(((Entity) this.player).level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (this.slapcook$lastNonAttackTick != Long.MIN_VALUE
                && serverLevel.getGameTime() - this.slapcook$lastNonAttackTick <= 2L) {
            return;
        }
        SlapCookLogic.onPlayerPunch(serverLevel, this.player, this.slapcook$lavaTracker);
    }

    @Unique
    private void slapcook$recordNonAttackTick() {
        if (((Entity) this.player).level() instanceof ServerLevel serverLevel) {
            this.slapcook$lastNonAttackTick = serverLevel.getGameTime();
        }
    }
}
