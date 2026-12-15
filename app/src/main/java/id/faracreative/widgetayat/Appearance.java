package id.faracreative.widgetayat;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Tampilan dan aksi ketuk widget. {@code widgetId == 0} = bawaan (dipakai widget yang belum diatur sendiri);
 * {@code widgetId > 0} = pengaturan khusus satu widget, bila ada, menimpa bawaan per kunci.
 */
final class Appearance {
    static final int THEME_DARK = 0;
    static final int THEME_LIGHT = 1;

    static final int TAP_NEXT = 0;
    static final int TAP_FULL = 1;
    static final int TAP_APP = 2;
    static final int TAP_NONE = 3;

    static final int MIN_SP = 12;
    static final int MAX_SP = 28;

    static final String[] FONT_NAMES = {"Sistem (sans)", "Serif sistem", "Lora", "Nunito Sans", "Literata"};

    int theme = THEME_DARK;
    int opacity = 80;       // 0 transparan penuh .. 100 pekat
    int sizeSp = 15;        // tetap, tidak berubah per kutipan
    int font = 1;           // indeks FONT_NAMES
    int tap = TAP_FULL;
    boolean center = true;
    boolean showTag = true;
    boolean showSrc = true;
    boolean arab = false;

    private static String key(int id, String name) {
        return id == 0 ? "ap_" + name : "w" + id + "_ap_" + name;
    }

    private static int geti(SharedPreferences p, int id, String n, int d) {
        int g = p.getInt(key(0, n), d);
        return id == 0 ? g : p.getInt(key(id, n), g);
    }

    private static boolean getb(SharedPreferences p, int id, String n, boolean d) {
        boolean g = p.getBoolean(key(0, n), d);
        return id == 0 ? g : p.getBoolean(key(id, n), g);
    }

    static Appearance load(Context c, int id) {
        SharedPreferences p = Settings.p(c);
        Appearance a = new Appearance();
        a.theme = geti(p, id, "theme", a.theme);
        a.opacity = clamp(geti(p, id, "opacity", a.opacity), 0, 100);
        a.sizeSp = clamp(geti(p, id, "size", a.sizeSp), MIN_SP, MAX_SP);
        a.font = clamp(geti(p, id, "font", a.font), 0, FONT_NAMES.length - 1);
        a.tap = clamp(geti(p, id, "tap", a.tap), 0, 3);
        a.center = getb(p, id, "center", a.center);
        a.showTag = getb(p, id, "tag", a.showTag);
        a.showSrc = getb(p, id, "src", a.showSrc);
        a.arab = getb(p, id, "arab", a.arab);
        return a;
    }

    void save(Context c, int id) {
        Settings.p(c).edit()
                .putInt(key(id, "theme"), theme)
                .putInt(key(id, "opacity"), opacity)
                .putInt(key(id, "size"), sizeSp)
                .putInt(key(id, "font"), font)
                .putInt(key(id, "tap"), tap)
                .putBoolean(key(id, "center"), center)
                .putBoolean(key(id, "tag"), showTag)
                .putBoolean(key(id, "src"), showSrc)
                .putBoolean(key(id, "arab"), arab)
                .apply();
    }

    /** Hapus pengaturan khusus satu widget (dipanggil saat widget dihapus). */
    static void clear(Context c, int id) {
        if (id == 0) return;
        SharedPreferences.Editor e = Settings.p(c).edit();
        for (String n : new String[]{"theme", "opacity", "size", "font", "tap", "center", "tag", "src", "arab"}) {
            e.remove(key(id, n));
        }
        e.apply();
    }

    static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
