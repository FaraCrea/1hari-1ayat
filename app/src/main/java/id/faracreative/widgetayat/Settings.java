package id.faracreative.widgetayat;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** Pengaturan dan status kecil, disimpan lokal di SharedPreferences. Tidak ada data pribadi. */
final class Settings {
    static final int[] HOUR_CHOICES = {1, 3, 6, 12};
    static final int[] DAILY_HOURS = {5, 6, 7, 12, 18, 19, 20, 21};

    static final int SHARE_ASK = 0;
    static final int SHARE_TEXT = 1;
    static final int SHARE_IMAGE = 2;

    private static final String NAME = "widgetayat";

    private Settings() {
    }

    static SharedPreferences p(Context c) {
        return c.getApplicationContext().getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    // ---- Isi dan pergantian

    static int kind(Context c) { return p(c).getInt("kind", Quotes.KIND_MIX); }
    static void setKind(Context c, int v) { p(c).edit().putInt("kind", v).apply(); }

    static int trigger(Context c) { return p(c).getInt("trigger", Trigger.SCREEN_ON); }
    static void setTrigger(Context c, int v) { p(c).edit().putInt("trigger", v).apply(); }

    static int hoursIndex(Context c) {
        int i = p(c).getInt("hours_idx", 1);
        return i < 0 || i >= HOUR_CHOICES.length ? 1 : i;
    }
    static void setHoursIndex(Context c, int v) { p(c).edit().putInt("hours_idx", v).apply(); }
    static int hours(Context c) { return HOUR_CHOICES[hoursIndex(c)]; }

    static boolean serviceOn(Context c) { return p(c).getBoolean("service_on", true); }
    static void setServiceOn(Context c, boolean v) { p(c).edit().putBoolean("service_on", v).apply(); }

    /** Butuh service layar? Hanya untuk mode "layar menyala" dan "kunci dibuka". */
    static boolean needsService(Context c) {
        int t = trigger(c);
        return t == Trigger.SCREEN_ON || t == Trigger.UNLOCK;
    }

    static boolean timeAware(Context c) { return p(c).getBoolean("time_aware", true); }
    static void setTimeAware(Context c, boolean v) { p(c).edit().putBoolean("time_aware", v).apply(); }

    // ---- Favorit, disembunyikan, tema, sudah tampil

    static int favMode(Context c) { return p(c).getInt("fav_mode", Quotes.FAV_OFTEN); }
    static void setFavMode(Context c, int v) { p(c).edit().putInt("fav_mode", v).apply(); }

    private static Set<String> set(Context c, String key) {
        return new HashSet<>(p(c).getStringSet(key, Collections.<String>emptySet()));
    }

    private static boolean toggle(Context c, String key, String value) {
        Set<String> s = set(c, key);
        boolean now = s.add(value);
        if (!now) s.remove(value);
        p(c).edit().putStringSet(key, s).apply();
        return now;
    }

    static Set<String> favs(Context c) { return set(c, "favs"); }
    /** True bila sekarang menjadi favorit. */
    static boolean toggleFav(Context c, String key) { return toggle(c, "favs", key); }

    static Set<String> hidden(Context c) { return set(c, "hidden"); }
    /** True bila sekarang disembunyikan. */
    static boolean toggleHidden(Context c, String key) { return toggle(c, "hidden", key); }

    /** Tema yang dimatikan pengguna (kutipan bertema ini tidak dipilih). */
    static Set<String> blockedTags(Context c) { return set(c, "blocked_tags"); }
    static void setBlockedTags(Context c, Set<String> s) { p(c).edit().putStringSet("blocked_tags", s).apply(); }

    /** Kutipan yang sudah tampil pada putaran acak ini (satu string, dipisah koma, agar ringan ditulis). */
    static Set<String> seen(Context c) {
        String s = p(c).getString("seen", "");
        Set<String> out = new HashSet<>();
        if (!s.isEmpty()) Collections.addAll(out, s.split(","));
        return out;
    }
    static void addSeen(Context c, String key) {
        String s = p(c).getString("seen", "");
        p(c).edit().putString("seen", s.isEmpty() ? key : s + "," + key).apply();
    }
    static void clearSeen(Context c) { p(c).edit().putString("seen", "").apply(); }

    // ---- Layar penuh

    static boolean latin(Context c) { return p(c).getBoolean("latin", true); }
    static void setLatin(Context c, boolean v) { p(c).edit().putBoolean("latin", v).apply(); }

    // ---- Mode tenang

    static boolean quietOn(Context c) { return p(c).getBoolean("quiet_on", false); }
    static void setQuietOn(Context c, boolean v) { p(c).edit().putBoolean("quiet_on", v).apply(); }
    static int quietStart(Context c) { return p(c).getInt("quiet_start", 22); }
    static void setQuietStart(Context c, int v) { p(c).edit().putInt("quiet_start", v).apply(); }
    static int quietEnd(Context c) { return p(c).getInt("quiet_end", 4); }
    static void setQuietEnd(Context c, int v) { p(c).edit().putInt("quiet_end", v).apply(); }

    static boolean quietNow(Context c) {
        int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        return TimeRules.isQuiet(quietOn(c), quietStart(c), quietEnd(c), hour);
    }

    // ---- Notifikasi harian

    static boolean dailyOn(Context c) { return p(c).getBoolean("daily_on", false); }
    static void setDailyOn(Context c, boolean v) { p(c).edit().putBoolean("daily_on", v).apply(); }
    static int dailyHour(Context c) { return p(c).getInt("daily_hour", 6); }
    static void setDailyHour(Context c, int v) { p(c).edit().putInt("daily_hour", v).apply(); }

    // ---- Bagikan

    static int shareMode(Context c) { return p(c).getInt("share_mode", SHARE_ASK); }
    static void setShareMode(Context c, int v) { p(c).edit().putInt("share_mode", v).apply(); }
    static int shareBg(Context c) { return p(c).getInt("share_bg", 0); }
    static void setShareBg(Context c, int v) { p(c).edit().putInt("share_bg", v).apply(); }
    static int shareSize(Context c) { return Math.max(60, Math.min(140, p(c).getInt("share_size", 100))); }
    static void setShareSize(Context c, int v) { p(c).edit().putInt("share_size", v).apply(); }
    static boolean shareHeader(Context c) { return p(c).getBoolean("share_header", true); }
    static void setShareHeader(Context c, boolean v) { p(c).edit().putBoolean("share_header", v).apply(); }
    static boolean shareGrain(Context c) { return p(c).getBoolean("share_grain", false); }
    static void setShareGrain(Context c, boolean v) { p(c).edit().putBoolean("share_grain", v).apply(); }
    static boolean shareArab(Context c) { return p(c).getBoolean("share_arab", true); }
    static void setShareArab(Context c, boolean v) { p(c).edit().putBoolean("share_arab", v).apply(); }

    // ---- Pembaruan dan bantuan

    static boolean autoUpdate(Context c) { return p(c).getBoolean("auto_update", true); }
    static void setAutoUpdate(Context c, boolean v) { p(c).edit().putBoolean("auto_update", v).apply(); }
    static long lastUpdateCheck(Context c) { return p(c).getLong("last_update_check", 0); }
    static void setLastUpdateCheck(Context c, long v) { p(c).edit().putLong("last_update_check", v).apply(); }
    static boolean firstRunDone(Context c) { return p(c).getBoolean("first_run_done", false); }
    static void setFirstRunDone(Context c) { p(c).edit().putBoolean("first_run_done", true).apply(); }

    // ---- Status kutipan yang sedang tampil

    static int lastIndex(Context c) { return p(c).getInt("last_index", -1); }
    static long lastMs(Context c) { return p(c).getLong("last_ms", 0); }
    static int lastDay(Context c) { return p(c).getInt("last_day", 0); }

    static void remember(Context c, int index, long ms, int day) {
        p(c).edit().putInt("last_index", index).putLong("last_ms", ms).putInt("last_day", day).apply();
    }
}
