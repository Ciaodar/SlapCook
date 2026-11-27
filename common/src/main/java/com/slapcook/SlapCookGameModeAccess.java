package com.slapcook;

/**
 * Duck interface implemented by {@code ServerPlayerGameModeMixin} to coordinate block-breaking
 * and fire-extinguishing swings with lava-punch detection.
 */
public interface SlapCookGameModeAccess {

    boolean slapcook$consumeMiningHoldSwing();

    long slapcook$getLastFireExtinguishTick();
}
