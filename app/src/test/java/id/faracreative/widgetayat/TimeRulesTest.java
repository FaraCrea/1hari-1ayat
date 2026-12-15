package id.faracreative.widgetayat;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TimeRulesTest {
    @Test
    public void everyHourHasASlot() {
        for (int h = 0; h < 24; h++) assertTrue(TimeRules.preferred(h).length > 0);
    }

    @Test
    public void slotsFollowTheDay() {
        assertArrayEquals(TimeRules.PAGI, TimeRules.preferred(4));
        assertArrayEquals(TimeRules.PAGI, TimeRules.preferred(10));
        assertArrayEquals(TimeRules.SIANG, TimeRules.preferred(11));
        assertArrayEquals(TimeRules.SORE, TimeRules.preferred(15));
        assertArrayEquals(TimeRules.MALAM, TimeRules.preferred(19));
        assertArrayEquals(TimeRules.MALAM, TimeRules.preferred(2));
    }

    @Test
    public void quietWrapsAroundMidnight() {
        assertTrue(TimeRules.isQuiet(true, 22, 4, 22));
        assertTrue(TimeRules.isQuiet(true, 22, 4, 23));
        assertTrue(TimeRules.isQuiet(true, 22, 4, 0));
        assertTrue(TimeRules.isQuiet(true, 22, 4, 3));
        assertFalse(TimeRules.isQuiet(true, 22, 4, 4));
        assertFalse(TimeRules.isQuiet(true, 22, 4, 12));
        assertFalse(TimeRules.isQuiet(true, 22, 4, 21));
    }

    @Test
    public void quietSameDayRangeAndOff() {
        assertTrue(TimeRules.isQuiet(true, 1, 5, 2));
        assertFalse(TimeRules.isQuiet(true, 1, 5, 5));
        assertFalse(TimeRules.isQuiet(false, 22, 4, 23));
        assertFalse(TimeRules.isQuiet(true, 3, 3, 3));
    }
}
