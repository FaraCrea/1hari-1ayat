package id.faracreative.widgetayat;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Semua pengaturan. Nama berkas dan kunci sama dengan versi 3.x agar pembaruan dan cadangan lama tetap terbaca. */
public final class Prefs {
    public static final String FILE = "widgetayat";

    public static final int TRIGGER_SCREEN = 0, TRIGGER_UNLOCK = 1, TRIGGER_HOURS = 2, TRIGGER_DAILY = 3;
    public static final int[] HOUR_CHOICES = {1, 3, 6, 12};
    public static final int TAP_NEXT = 0, TAP_FULLSCREEN = 1, TAP_APP = 2, TAP_NONE = 3;

    private Prefs() {}

    public static SharedPreferences p(Context c) { return c.getApplicationContext().getSharedPreferences(FILE, 0); }

    public static int i(Context c, String k, int d) { return p(c).getInt(k, d); }
    public static boolean b(Context c, String k, boolean d) { return p(c).getBoolean(k, d); }
    public static long l(Context c, String k, long d) { return p(c).getLong(k, d); }
    public static String s(Context c, String k, String d) { return p(c).getString(k, d); }
    public static void put(Context c, String k, int v) { p(c).edit().putInt(k, v).apply(); }
    public static void put(Context c, String k, boolean v) { p(c).edit().putBoolean(k, v).apply(); }
    public static void put(Context c, String k, long v) { p(c).edit().putLong(k, v).apply(); }
    public static void put(Context c, String k, String v) { p(c).edit().putString(k, v).apply(); }

    public static HashSet<String> set(Context c, String k) {
        return new HashSet<>(p(c).getStringSet(k, Collections.<String>emptySet()));
    }

    /** Membalik keanggotaan; mengembalikan true bila sekarang termasuk. */
    public static boolean toggle(Context c, String k, String v) {
        HashSet<String> s = set(c, k);
        boolean now = !s.remove(v);
        if (now) s.add(v);
        p(c).edit().putStringSet(k, s).apply();
        return now;
    }

    public static int trigger(Context c) { return Math.max(0, Math.min(3, i(c, "trigger", TRIGGER_SCREEN))); }
    public static int hoursIndex(Context c) {
        int v = i(c, "hours_idx", 1);
        return v >= 0 && v < HOUR_CHOICES.length ? v : 1;
    }
    public static int hours(Context c) { return HOUR_CHOICES[hoursIndex(c)]; }
    public static boolean serviceOn(Context c) { return b(c, "service_on", true); }
    public static int kind(Context c) { return Math.max(0, Math.min(2, i(c, "kind", 0))); }
    public static int favMode(Context c) { return Math.max(0, Math.min(2, i(c, "fav_mode", 1))); }
    public static boolean timeAware(Context c) { return b(c, "time_aware", true); }
    public static int hijriOffset(Context c) { return Math.max(-2, Math.min(2, i(c, "hijri_offset", 0))); }
    /** 0 ikuti sistem, 1 terang, 2 gelap. */
    public static int appTheme(Context c) { return Math.max(0, Math.min(2, i(c, "app_theme", 0))); }
    /** 0 Amiri Quran, 1 Amiri, 2 huruf Arab sistem. */
    public static int arabFont(Context c) { return Math.max(0, Math.min(2, i(c, "arab_font", 0))); }
    public static boolean sameQuoteAllWidgets(Context c) { return b(c, "same_all", true); }

    /** Riwayat kunci kutipan yang pernah tampil, terbaru dulu. */
    public static List<String> history(Context c) {
        String h = s(c, "history", "");
        if (h.isEmpty()) return new ArrayList<>();
        return new ArrayList<>(Arrays.asList(h.split(",")));
    }

    public static void pushHistory(Context c, String key) {
        List<String> h = history(c);
        h.remove(key);
        h.add(0, key);
        while (h.size() > 60) h.remove(h.size() - 1);
        put(c, "history", String.join(",", h));
    }

    public static Set<String> seen(Context c) {
        String s = s(c, "seen", "");
        HashSet<String> out = new HashSet<>();
        if (!s.isEmpty()) Collections.addAll(out, s.split(","));
        return out;
    }

    public static void addSeen(Context c, String key) {
        String s = s(c, "seen", "");
        put(c, "seen", s.isEmpty() ? key : s + "," + key);
    }

    public static int dayIndex(java.util.Calendar cal) {
        return cal.get(java.util.Calendar.YEAR) * 1000 + cal.get(java.util.Calendar.DAY_OF_YEAR);
    }

    /** Catat hari aktif untuk hitungan hari beruntun (istiqamah). */
    public static void markActiveDay(Context c) {
        java.util.Calendar now = java.util.Calendar.getInstance();
        int today = dayIndex(now);
        int last = i(c, "streak_last", 0);
        if (last == today) return;
        java.util.Calendar y = java.util.Calendar.getInstance();
        y.add(java.util.Calendar.DAY_OF_YEAR, -1);
        int streak = last == dayIndex(y) ? i(c, "streak_days", 0) + 1 : 1;
        p(c).edit().putInt("streak_last", today).putInt("streak_days", streak)
                .putInt("streak_best", Math.max(streak, i(c, "streak_best", 0))).apply();
    }

    public static int streak(Context c) {
        java.util.Calendar now = java.util.Calendar.getInstance();
        int last = i(c, "streak_last", 0);
        java.util.Calendar y = java.util.Calendar.getInstance();
        y.add(java.util.Calendar.DAY_OF_YEAR, -1);
        if (last == dayIndex(now) || last == dayIndex(y)) return i(c, "streak_days", 0);
        return 0;
    }
}
