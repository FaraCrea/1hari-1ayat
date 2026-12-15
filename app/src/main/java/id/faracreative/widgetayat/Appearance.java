package id.faracreative.widgetayat;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

/**
 * Tampilan widget. Kunci global "ap_x" dan per widget "w{id}_ap_x", sama dengan versi 3.x.
 * Tema 0 Gelap dan 1 Terang tetap bermakna sama; 2–4 baru.
 */
public final class Appearance {
    public static final String[] FONT_NAMES = {"Sistem (sans)", "Serif sistem", "Lora", "Nunito Sans", "Literata"};
    public static final String[] THEME_NAMES = {"Gelap", "Terang", "Zamrud", "Pasir", "Ikuti sistem"};
    public static final String[] TAP_NAMES = {"Ganti kutipan", "Buka layar penuh", "Buka aplikasi (pengaturan)", "Tidak ada aksi"};

    public int theme = 0;
    public int opacity = 80;
    public int sizeSp = 15;
    public int font = 1;
    public int tap = 1;
    public boolean center = true;
    public boolean showTag = true;
    public boolean showSrc = true;
    public boolean arab = false;
    /** Baru di 4.0: tombol ganti kecil di pojok widget. */
    public boolean button = true;

    public static String key(int widgetId, String name) {
        return widgetId != 0 ? "w" + widgetId + "_ap_" + name : "ap_" + name;
    }

    private static int geti(SharedPreferences p, int id, String n, int d) {
        int v = p.getInt(key(0, n), d);
        return id != 0 ? p.getInt(key(id, n), v) : v;
    }

    private static boolean getb(SharedPreferences p, int id, String n, boolean d) {
        boolean v = p.getBoolean(key(0, n), d);
        return id != 0 ? p.getBoolean(key(id, n), v) : v;
    }

    public static Appearance load(Context c, int widgetId) {
        SharedPreferences p = Prefs.p(c);
        Appearance a = new Appearance();
        a.theme = clamp(geti(p, widgetId, "theme", a.theme), 0, THEME_NAMES.length - 1);
        a.opacity = clamp(geti(p, widgetId, "opacity", a.opacity), 0, 100);
        a.sizeSp = clamp(geti(p, widgetId, "size", a.sizeSp), 12, 28);
        a.font = clamp(geti(p, widgetId, "font", a.font), 0, 4);
        a.tap = clamp(geti(p, widgetId, "tap", a.tap), 0, 3);
        a.center = getb(p, widgetId, "center", a.center);
        a.showTag = getb(p, widgetId, "tag", a.showTag);
        a.showSrc = getb(p, widgetId, "src", a.showSrc);
        a.arab = getb(p, widgetId, "arab", a.arab);
        a.button = getb(p, widgetId, "btn", a.button);
        return a;
    }

    public void save(Context c, int widgetId) {
        Prefs.p(c).edit()
                .putInt(key(widgetId, "theme"), theme).putInt(key(widgetId, "opacity"), opacity)
                .putInt(key(widgetId, "size"), sizeSp).putInt(key(widgetId, "font"), font)
                .putInt(key(widgetId, "tap"), tap).putBoolean(key(widgetId, "center"), center)
                .putBoolean(key(widgetId, "tag"), showTag).putBoolean(key(widgetId, "src"), showSrc)
                .putBoolean(key(widgetId, "arab"), arab).putBoolean(key(widgetId, "btn"), button)
                .apply();
    }

    /** Hapus pengaturan khusus satu widget sehingga kembali mengikuti bawaan. */
    public static void clear(Context c, int widgetId) {
        if (widgetId == 0) return;
        SharedPreferences.Editor e = Prefs.p(c).edit();
        String pre = "w" + widgetId + "_";
        for (String k : Prefs.p(c).getAll().keySet()) if (k.startsWith(pre)) e.remove(k);
        e.apply();
    }

    public static boolean hasOwn(Context c, int widgetId) {
        String pre = "w" + widgetId + "_ap_";
        for (String k : Prefs.p(c).getAll().keySet()) if (k.startsWith(pre)) return true;
        return false;
    }

    private static int clamp(int v, int lo, int hi) { return Math.max(lo, Math.min(hi, v)); }

    /** Warna: {latar, teks utama, aksen, teks redup}. */
    public int[] colors(Context c) {
        int t = theme;
        if (t == 4) {
            int night = c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            t = night == Configuration.UI_MODE_NIGHT_YES ? 0 : 1;
        }
        switch (t) {
            case 1: return new int[]{0xFFF7F4EC, 0xFF1B2420, 0xFF8A6A1F, 0xFF5E6862};
            case 2: return new int[]{0xFF123B2F, 0xFFF3EFE2, 0xFFE9C77B, 0xFFB5CBC1};
            case 3: return new int[]{0xFFEFE3C8, 0xFF3A2C14, 0xFF7A5418, 0xFF6D5D42};
            default: return new int[]{0xFF0E1513, 0xFFF2EEE3, 0xFFE2B866, 0xFFAAB5AF};
        }
    }
}
