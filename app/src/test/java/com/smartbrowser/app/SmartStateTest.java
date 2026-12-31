package com.smartbrowser.app;

import org.junit.Test;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

public class SmartStateTest {

    @Test
    public void shieldPillFormatsExactUpTo999ThenCompactKUpTo10K() {
        assertEquals("0", SmartState.formatShieldPillCount(0));
        assertEquals("388", SmartState.formatShieldPillCount(388));
        assertEquals("999", SmartState.formatShieldPillCount(999));
        assertEquals("1K", SmartState.formatShieldPillCount(1000));
        assertEquals("1K", SmartState.formatShieldPillCount(1050));
        assertEquals("1.2K", SmartState.formatShieldPillCount(1200));
        assertEquals("1.2K", SmartState.formatShieldPillCount(1299));
        assertEquals("9.9K", SmartState.formatShieldPillCount(9999));
        assertEquals("10K", SmartState.formatShieldPillCount(10000));
    }

    @Test
    public void privacyReportFormatsFullCountWithCommasUpTo10K() {
        assertEquals("0", SmartState.formatFullBlockedCount(0));
        assertEquals("999", SmartState.formatFullBlockedCount(999));
        assertEquals("1,200", SmartState.formatFullBlockedCount(1200));
        assertEquals("10,000", SmartState.formatFullBlockedCount(10000));
    }

    @Test
    public void blockedCountersStopAt10KThenAutoResetToZero() {
        assertArrayEquals(new int[]{9999, 9000, 999},
            SmartState.computeNextBlockedCounters(9998, 8999, 999, 1, 1, 0));

        // Hitting or crossing from <10K reaches 10,000 first so 10K / 10,000 is visible
        assertArrayEquals(new int[]{10000, 9001, 999},
            SmartState.computeNextBlockedCounters(9999, 9000, 999, 1, 1, 0));
        assertArrayEquals(new int[]{10000, 9002, 998},
            SmartState.computeNextBlockedCounters(9998, 9000, 998, 5, 4, 1));

        // Next block after reaching 10,000 resets all counters to 0 automatically
        assertArrayEquals(new int[]{0, 0, 0},
            SmartState.computeNextBlockedCounters(10000, 9000, 1000, 1, 1, 0));

        // Legacy overflow (>10K) resets cleanly to 0
        assertArrayEquals(new int[]{0, 0, 0},
            SmartState.computeNextBlockedCounters(15000, 14000, 1000, 1, 1, 0));
    }
}
