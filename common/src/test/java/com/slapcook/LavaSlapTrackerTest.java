package com.slapcook;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for {@link LavaSlapTracker}.
 */
public class LavaSlapTrackerTest {

    @Test
    @DisplayName("3 hits spaced >= 2 ticks apart progress from 1 -> 2 -> COOKED(3)")
    void threeSpacedHitsCookItem() {
        LavaSlapTracker<String> tracker = new LavaSlapTracker<>();
        String item = "beef";

        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.PROGRESS, 1),
                tracker.recordHit(item, 100L));
        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.PROGRESS, 2),
                tracker.recordHit(item, 102L));
        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.COOKED, 3),
                tracker.recordHit(item, 104L));
    }

    @Test
    @DisplayName("Subsequent 3 hits after cooking start a fresh cycle")
    void subsequentCycleStartsFresh() {
        LavaSlapTracker<String> tracker = new LavaSlapTracker<>();
        String item = "porkchop";

        tracker.recordHit(item, 10L);
        tracker.recordHit(item, 12L);
        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.COOKED, 3),
                tracker.recordHit(item, 14L));

        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.PROGRESS, 1),
                tracker.recordHit(item, 16L));
        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.PROGRESS, 2),
                tracker.recordHit(item, 18L));
        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.COOKED, 3),
                tracker.recordHit(item, 20L));
    }

    @Test
    @DisplayName("Switching items mid-cycle resets progress to 1 for the new item")
    void itemSwitchMidCycleResetsProgress() {
        LavaSlapTracker<String> tracker = new LavaSlapTracker<>();

        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.PROGRESS, 1),
                tracker.recordHit("chicken", 10L));
        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.PROGRESS, 2),
                tracker.recordHit("chicken", 12L));

        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.PROGRESS, 1),
                tracker.recordHit("cod", 14L));
    }

    @Test
    @DisplayName("Timeout > 200 ticks resets progress, while exactly 200 ticks does not reset")
    void timeoutBehavior() {
        LavaSlapTracker<String> tracker = new LavaSlapTracker<>();
        String item = "mutton";

        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.PROGRESS, 1),
                tracker.recordHit(item, 100L));
        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.PROGRESS, 2),
                tracker.recordHit(item, 300L));

        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.PROGRESS, 1),
                tracker.recordHit(item, 501L));
    }

    @Test
    @DisplayName("Same-tick and 1-tick interval hits are ignored without changing hit count")
    void duplicateAndTooFastHitsIgnored() {
        LavaSlapTracker<String> tracker = new LavaSlapTracker<>();
        String item = "potato";

        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.PROGRESS, 1),
                tracker.recordHit(item, 50L));
        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.IGNORED, 1),
                tracker.recordHit(item, 50L));
        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.IGNORED, 1),
                tracker.recordHit(item, 51L));
        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.PROGRESS, 2),
                tracker.recordHit(item, 52L));
    }

    @Test
    @DisplayName("Null item returns IGNORED(0) and leaves tracked progress intact")
    void nullItemReturnsIgnoredZero() {
        LavaSlapTracker<String> tracker = new LavaSlapTracker<>();

        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.IGNORED, 0),
                tracker.recordHit(null, 10L));
        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.PROGRESS, 1),
                tracker.recordHit("salmon", 10L));
        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.IGNORED, 0),
                tracker.recordHit(null, 12L));
        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.PROGRESS, 2),
                tracker.recordHit("salmon", 12L));
    }

    @Test
    @DisplayName("reset() clears tracked progress")
    void resetClearsProgress() {
        LavaSlapTracker<String> tracker = new LavaSlapTracker<>();
        String item = "rabbit";

        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.PROGRESS, 1),
                tracker.recordHit(item, 10L));
        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.PROGRESS, 2),
                tracker.recordHit(item, 12L));

        tracker.reset();

        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.PROGRESS, 1),
                tracker.recordHit(item, 14L));
    }

    @Test
    @DisplayName("Custom hitsRequired = 1 cooks immediately on first hit")
    void customHitsRequiredOneCooksImmediately() {
        LavaSlapTracker<String> tracker = new LavaSlapTracker<>();

        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.COOKED, 1),
                tracker.recordHit("beef", 10L, 1));
        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.COOKED, 1),
                tracker.recordHit("beef", 12L, 1));
    }

    @Test
    @DisplayName("Custom hitsRequired = 5 requires 5 hits to cook")
    void customHitsRequiredFiveRequiresFiveHits() {
        LavaSlapTracker<String> tracker = new LavaSlapTracker<>();
        String item = "porkchop";

        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.PROGRESS, 1),
                tracker.recordHit(item, 10L, 5));
        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.PROGRESS, 2),
                tracker.recordHit(item, 12L, 5));
        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.PROGRESS, 3),
                tracker.recordHit(item, 14L, 5));
        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.PROGRESS, 4),
                tracker.recordHit(item, 16L, 5));
        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.COOKED, 5),
                tracker.recordHit(item, 18L, 5));
    }

    @Test
    @DisplayName("Custom hitsRequired <= 0 clamps to 1 and cooks immediately")
    void nonPositiveHitsRequiredClampsToOne() {
        LavaSlapTracker<String> tracker = new LavaSlapTracker<>();

        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.COOKED, 1),
                tracker.recordHit("chicken", 10L, 0));
        assertEquals(new LavaSlapTracker.HitResult(LavaSlapTracker.Status.COOKED, 1),
                tracker.recordHit("chicken", 12L, -4));
    }
}
