package id.faracreative.widgetayat;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TriggerTest {
    private static final long H = 3600_000L;

    private static boolean sc(int m, int hours, long last, long now, int lastDay, int today, int src) {
        return Trigger.shouldChange(m, hours, last, now, lastDay, today, src, false);
    }

    @Test
    public void firstRunAlwaysChanges() {
        for (int m = 0; m < 4; m++) assertTrue(sc(m, 3, 0, 1000, 0, 2026001, Trigger.SRC_EVENT));
        assertTrue(Trigger.shouldChange(0, 3, 0, 1000, 0, 1, Trigger.SRC_EVENT, true)); // walau jam tenang
    }

    @Test
    public void screenOnChangesButDebounces() {
        long last = 100_000;
        assertTrue(sc(Trigger.SCREEN_ON, 3, last, last + 5000, 1, 1, Trigger.SRC_EVENT));
        assertFalse(sc(Trigger.SCREEN_ON, 3, last, last + 500, 1, 1, Trigger.SRC_EVENT));
    }

    @Test
    public void screenModesIgnoreWidgetUpdate() {
        assertFalse(sc(Trigger.UNLOCK, 3, 1000, 1000 + 10 * H, 1, 1, Trigger.SRC_UPDATE));
    }

    @Test
    public void screenModesBackupAlarmOnlyAfter3h() {
        assertFalse(sc(Trigger.SCREEN_ON, 3, 1000, 1000 + 2 * H, 1, 1, Trigger.SRC_ALARM));
        assertTrue(sc(Trigger.SCREEN_ON, 3, 1000, 1000 + 3 * H, 1, 1, Trigger.SRC_ALARM));
    }

    @Test
    public void hoursModeWaitsForInterval() {
        assertFalse(sc(Trigger.HOURS, 6, 1000, 1000 + 5 * H, 1, 1, Trigger.SRC_ALARM));
        assertTrue(sc(Trigger.HOURS, 6, 1000, 1000 + 6 * H, 1, 1, Trigger.SRC_ALARM));
        assertTrue(sc(Trigger.HOURS, 6, 1000, 1000 + 7 * H, 1, 1, Trigger.SRC_UPDATE));
    }

    @Test
    public void dailyModeChangesOnlyWhenDayDiffers() {
        assertFalse(sc(Trigger.DAILY, 3, 1000, 1000 + 20 * H, 2026100, 2026100, Trigger.SRC_ALARM));
        assertTrue(sc(Trigger.DAILY, 3, 1000, 1000 + H, 2026100, 2026101, Trigger.SRC_ALARM));
    }

    @Test
    public void clockGoingBackwardsChanges() {
        assertTrue(sc(Trigger.HOURS, 6, 10 * H, 5 * H, 1, 1, Trigger.SRC_ALARM));
    }

    @Test
    public void quietHoursBlockEveryAutomaticChange() {
        for (int m = 0; m < 4; m++) {
            for (int src = 0; src < 3; src++) {
                assertFalse("mode " + m + " src " + src,
                        Trigger.shouldChange(m, 1, 1000, 1000 + 30 * H, 1, 2, src, true));
            }
        }
    }
}
