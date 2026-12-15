package id.faracreative.widgetayat;

import java.time.LocalDate;

/** Aturan waktu murni (tanpa Android): tema menurut waktu dan jam tenang. Diuji di src/test. */
final class TimeRules {
    /** Kata kunci tema (huruf kecil) yang cocok dengan label tema di quotes.txt. */
    static final String[] PAGI = {"pagi", "syukur", "tawakal", "rezeki", "berusaha", "optimisme", "bangun", "salat",
            "amal saleh", "ilmu", "rumah"};
    static final String[] SIANG = {"akhlak", "sedekah", "kejujuran", "sabar", "ilmu", "keadilan", "persaudaraan",
            "berbakti", "amanah", "silaturahmi", "keluarga"};
    static final String[] SORE = {"sore", "syukur", "sedekah", "doa", "zikir", "nikmat"};
    static final String[] MALAM = {"ketenangan", "taubat", "tidur", "kematian", "kemudahan", "rahmat", "muhasabah",
            "doa", "zikir", "allah dekat", "hati", "ampunan"};

    private TimeRules() {
    }

    /** Tema yang diutamakan pada jam tertentu (0..23). */
    static String[] preferred(int hour) {
        if (hour >= 4 && hour < 11) return PAGI;
        if (hour >= 11 && hour < 15) return SIANG;
        if (hour >= 15 && hour < 19) return SORE;
        return MALAM;
    }

    /** Kata kunci yang diutamakan sekarang: hari khusus bila ada, kalau tidak tema menurut jam. */
    static String[] preferred(int hour, LocalDate date) {
        String[] occasion = Occasions.keywords(date);
        return occasion != null ? occasion : preferred(hour);
    }

    /** Seperti di atas, dengan koreksi tanggal Hijriah dari pengguna. */
    static String[] preferred(int hour, LocalDate date, int hijriOffset) {
        String[] occasion = Occasions.keywords(date, hijriOffset);
        return occasion != null ? occasion : preferred(hour);
    }

    /** Apakah jam ini termasuk jam tenang (boleh melewati tengah malam). Mati bila tidak diaktifkan. */
    static boolean isQuiet(boolean on, int startHour, int endHour, int hour) {
        if (!on || startHour == endHour) return false;
        return startHour < endHour ? hour >= startHour && hour < endHour : hour >= startHour || hour < endHour;
    }
}
