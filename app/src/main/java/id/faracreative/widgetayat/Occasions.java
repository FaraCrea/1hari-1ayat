package id.faracreative.widgetayat;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.chrono.HijrahDate;
import java.time.temporal.ChronoField;

/**
 * Hari-hari khusus (murni, tanpa Android; java.time tersedia di Android 8+): Jumat, Senin-Kamis, Ramadan,
 * 1-10 Zulhijah. Kalender Hijriah memakai Umm al-Qura, bisa berbeda sehari dari pengamatan hilal setempat.
 * Hasilnya kata kunci (huruf kecil) yang dicocokkan dengan tema atau isi kutipan.
 */
final class Occasions {
    static final String[] RAMADAN = {"ramadan", "puasa", "lailatulqadar", "sahur", "berbuka"};
    static final String[] ZULHIJAH = {"arafah", "kurban", "sepuluh hari"};
    static final String[] JUMAT = {"jumat", "selawat"};
    static final String[] SENIN_KAMIS = {"senin", "kamis", "puasa"};

    private Occasions() {
    }

    /** Kata kunci hari ini, atau null bila bukan hari khusus. Urutan prioritas: Ramadan, Zulhijah, Jumat, Senin-Kamis. */
    static String[] keywords(LocalDate date) {
        HijrahDate h = HijrahDate.from(date);
        int month = h.get(ChronoField.MONTH_OF_YEAR);
        int day = h.get(ChronoField.DAY_OF_MONTH);
        DayOfWeek dow = date.getDayOfWeek();
        if (month == 9) return RAMADAN;
        if (month == 12 && day <= 10) return ZULHIJAH;
        if (dow == DayOfWeek.FRIDAY) return JUMAT;
        if (dow == DayOfWeek.MONDAY || dow == DayOfWeek.THURSDAY) return SENIN_KAMIS;
        return null;
    }
}
