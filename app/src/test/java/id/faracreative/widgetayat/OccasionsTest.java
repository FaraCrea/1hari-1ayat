package id.faracreative.widgetayat;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import org.junit.Test;

import java.time.LocalDate;
import java.time.chrono.HijrahDate;

public class OccasionsTest {
    private static LocalDate hijri(int y, int m, int d) {
        return LocalDate.from(HijrahDate.of(y, m, d));
    }

    @Test
    public void ramadanWinsOverEverything() {
        LocalDate d = hijri(1448, 9, 10);
        assertSame(Occasions.RAMADAN, Occasions.keywords(d));
        LocalDate friday = d;
        while (friday.getDayOfWeek() != java.time.DayOfWeek.FRIDAY) friday = friday.plusDays(1);
        // Jumat di bulan Ramadan tetap tema Ramadan
        LocalDate fridayInRamadan = hijri(1448, 9, 1);
        while (fridayInRamadan.getDayOfWeek() != java.time.DayOfWeek.FRIDAY) fridayInRamadan = fridayInRamadan.plusDays(1);
        assertSame(Occasions.RAMADAN, Occasions.keywords(fridayInRamadan));
    }

    @Test
    public void firstTenDaysOfDhulHijjah() {
        assertSame(Occasions.ZULHIJAH, Occasions.keywords(hijri(1447, 12, 1)));
        assertSame(Occasions.ZULHIJAH, Occasions.keywords(hijri(1447, 12, 10)));
    }

    @Test
    public void fridayMondayThursdayAndPlainDays() {
        // 2026-10-23 Jumat, 2026-10-26 Senin, 2026-10-29 Kamis, 2026-10-24 Sabtu (Rabiulakhir 1448: bukan hari khusus)
        assertSame(Occasions.JUMAT, Occasions.keywords(LocalDate.of(2026, 10, 23)));
        assertSame(Occasions.SENIN_KAMIS, Occasions.keywords(LocalDate.of(2026, 10, 26)));
        assertSame(Occasions.SENIN_KAMIS, Occasions.keywords(LocalDate.of(2026, 10, 29)));
        assertNull(Occasions.keywords(LocalDate.of(2026, 10, 24)));
    }

    @Test
    public void timeRulesUseOccasionBeforeHour() {
        assertArrayEquals(Occasions.JUMAT, TimeRules.preferred(8, LocalDate.of(2026, 10, 23)));
        assertArrayEquals(TimeRules.PAGI, TimeRules.preferred(8, LocalDate.of(2026, 10, 24)));
        assertArrayEquals(TimeRules.MALAM, TimeRules.preferred(22, LocalDate.of(2026, 10, 24)));
    }
}
