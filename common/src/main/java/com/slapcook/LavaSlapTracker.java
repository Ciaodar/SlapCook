package com.slapcook;

/**
 * Tracks consecutive punches against lava to cook a held item after {@link #HITS_REQUIRED} valid hits.
 *
 * @param <T> the item type key (typically {@code net.minecraft.world.item.Item})
 */
public final class LavaSlapTracker<T> {

    public static final int HITS_REQUIRED = 3;
    public static final long RESET_TIMEOUT_TICKS = 200L;
    public static final long MIN_HIT_INTERVAL_TICKS = 2L;

    public enum Status {
        IGNORED,
        PROGRESS,
        COOKED
    }

    public record HitResult(Status status, int hitCount) {
    }

    private T trackedItem;
    private int hitCount;
    private long lastHitTick = Long.MIN_VALUE;

    /**
     * Records a punch against lava or fire with the given item at {@code gameTime}.
     */
    public HitResult recordHit(T item, long gameTime) {
        return recordHit(item, gameTime, HITS_REQUIRED);
    }

    /**
     * Records a punch against lava or fire with the given item at {@code gameTime}
     * requiring {@code hitsRequired} valid hits (clamped to at least 1).
     */
    public HitResult recordHit(T item, long gameTime, int hitsRequired) {
        int targetHits = Math.max(1, hitsRequired);
        if (item == null) {
            return new HitResult(Status.IGNORED, 0);
        }
        if (this.lastHitTick != Long.MIN_VALUE
                && gameTime >= this.lastHitTick
                && gameTime - this.lastHitTick < MIN_HIT_INTERVAL_TICKS) {
            return new HitResult(Status.IGNORED, this.hitCount);
        }
        if (this.trackedItem != item
                || this.lastHitTick == Long.MIN_VALUE
                || gameTime < this.lastHitTick
                || gameTime - this.lastHitTick > RESET_TIMEOUT_TICKS) {
            this.hitCount = 0;
            this.trackedItem = item;
        }

        this.lastHitTick = gameTime;
        this.hitCount++;

        if (this.hitCount >= targetHits) {
            this.hitCount = 0;
            this.trackedItem = null;
            return new HitResult(Status.COOKED, targetHits);
        }
        return new HitResult(Status.PROGRESS, this.hitCount);
    }

    /**
     * Clears the currently tracked item and hit progress.
     */
    public void reset() {
        this.trackedItem = null;
        this.hitCount = 0;
    }
}
