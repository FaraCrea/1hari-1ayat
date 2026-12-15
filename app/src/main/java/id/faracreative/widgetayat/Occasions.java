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

    /**
     * Sama seperti {@link #keywords(LocalDate)}, dengan koreksi tanggal Hijriah dari pengguna (-2..+2 hari), karena
     * awal bulan versi Kemenag bisa berbeda dari Umm al-Qura. Hari Jumat/Senin/Kamis tetap dari tanggal Masehi.
     */
    static String[] keywords(LocalDate date, int hijriOffset) {
        if (hijriOffset == 0) return keywords(date);
        HijrahDate h = HijrahDate.from(date.plusDays(hijriOffset));
        int month = h.get(ChronoField.MONTH_OF_YEAR);
        int day = h.get(ChronoField.DAY_OF_MONTH);
        DayOfWeek dow = date.getDayOfWeek();
        if (month == 9) return RAMADAN;
        if (month == 12 && day <= 10) return ZULHIJAH;
        if (dow == DayOfWeek.FRIDAY) return JUMAT;
        if (dow == DayOfWeek.MONDAY || dow == DayOfWeek.THURSDAY) return SENIN_KAMIS;
        return null;
    }

    /** Nama hari khusus untuk ditampilkan di Beranda, atau null. */
    static String name(LocalDate date, int hijriOffset) {
        try {
            HijrahDate h = HijrahDate.from(date.plusDays(hijriOffset));
            int month = h.get(ChronoField.MONTH_OF_YEAR), day = h.get(ChronoField.DAY_OF_MONTH);
            if (month == 9) return "Ramadan";
            if (month == 12 && day <= 10) return day == 9 ? "Hari Arafah" : day == 10 ? "Iduladha" : "10 hari awal Zulhijah";
        } catch (RuntimeException ignored) {
        }
        DayOfWeek dow = date.getDayOfWeek();
        if (dow == DayOfWeek.FRIDAY) return "Jumat";
        if (dow == DayOfWeek.MONDAY) return "Senin";
        if (dow == DayOfWeek.THURSDAY) return "Kamis";
        return null;
    }

    static String partOfDay(int hour) {
        if (hour >= 4 && hour < 11) return "pagi";
        if (hour >= 11 && hour < 15) return "siang";
        if (hour >= 15 && hour < 19) return "sore";
        return "malam";
    }

    private static final String[] BULAN = {"Muharam", "Safar", "Rabiulawal", "Rabiulakhir", "Jumadilawal",
            "Jumadilakhir", "Rajab", "Syakban", "Ramadan", "Syawal", "Zulkaidah", "Zulhijah"};

    /** Tanggal Hijriah perkiraan (Umm al-Qura + koreksi), mis. "25 Jumadilakhir 1448 H". */
    static String hijriText(LocalDate date, int hijriOffset) {
        try {
            HijrahDate h = HijrahDate.from(date.plusDays(hijriOffset));
            return h.get(ChronoField.DAY_OF_MONTH) + " " + BULAN[h.get(ChronoField.MONTH_OF_YEAR) - 1] + " "
                    + h.get(ChronoField.YEAR_OF_ERA) + " H";
        } catch (RuntimeException e) {
            return "";
        }
    }
}
