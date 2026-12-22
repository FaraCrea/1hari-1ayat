package id.faracreative.widgetayat;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;

/** Aksi yang sama di beberapa layar. */
public final class Actions {
    private Actions() {}

    public static boolean isFav(Context c, Quotes.Quote q) { return Prefs.set(c, "favs").contains(q.key()); }
    public static boolean isHidden(Context c, Quotes.Quote q) { return Prefs.set(c, "hidden").contains(q.key()); }

    public static boolean toggleFav(Context c, Quotes.Quote q) {
        boolean on = Prefs.toggle(c, "favs", q.key());
        Ui.toast(c, on ? "Disimpan ke favorit" : "Dihapus dari favorit");
        return on;
    }

    public static boolean toggleHidden(Context c, Quotes.Quote q) {
        boolean on = Prefs.toggle(c, "hidden", q.key());
        if (on && q.index == Prefs.i(c, "last_index", -1) && Engine.change(c) != null) {
            Ui.toastLong(c, "Disembunyikan. Widget diganti ke kutipan lain.");
        } else {
            Ui.toast(c, on ? "Kutipan ini tidak akan muncul lagi" : "Kutipan ditampilkan lagi");
        }
        return on;
    }

    public static void copy(Context c, Quotes.Quote q) {
        ClipboardManager cm = (ClipboardManager) c.getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("Kutipan", q.shareText(true, false)));
        Ui.toast(c, "Disalin");
    }

    public static void shareText(Activity a, Quotes.Quote q) {
        Intent i = new Intent(Intent.ACTION_SEND).setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, q.shareText(true, false));
        a.startActivity(Intent.createChooser(i, "Bagikan"));
    }

    /** share_mode: 0 tanya, 1 selalu teks, 2 selalu gambar (sama dengan 3.x). */
    public static void share(Activity a, Quotes.Quote q) {
        int mode = Prefs.i(a, "share_mode", 0);
        if (mode == 1) { shareText(a, q); return; }
        a.startActivity(new Intent(a, ShareActivity.class).putExtra("index", q.index).putExtra("image", mode == 2));
    }

    public static void open(Context c, Quotes.Quote q) {
        c.startActivity(new Intent(c, QuoteActivity.class).putExtra("index", q.index));
    }

    public static void openUrl(Context c, String url) {
        try {
            c.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            Ui.toast(c, "Tidak ada aplikasi untuk membuka tautan.");
        }
    }

    public static void batterySettings(Activity a) {
        try {
            a.startActivity(new Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
        } catch (Exception e) {
            a.startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + a.getPackageName())));
        }
    }

    public static boolean batteryFree(Context c) {
        android.os.PowerManager pm = (android.os.PowerManager) c.getSystemService(Context.POWER_SERVICE);
        return pm != null && pm.isIgnoringBatteryOptimizations(c.getPackageName());
    }
}
