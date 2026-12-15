package id.faracreative.widgetayat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.widget.ProgressBar;


import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.function.Consumer;

/**
 * Bagian Android dari pembaruan (logika murni di Updater, diuji). Sama seperti 3.x: APK hanya dipasang bila catatan rilis memuat sha256
 * dan berkas yang diunduh cocok dengannya.
 */
public final class Updates {
    static final Handler UI = new Handler(Looper.getMainLooper());
    public static volatile Updater.Info available;

    private Updates() {}

    public static String versionName(Context c) {
        try { return c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName; }
        catch (PackageManager.NameNotFoundException e) { return "?"; }
    }

    static String httpGet() throws IOException {
        HttpURLConnection h = (HttpURLConnection) new URL(Updater.API_LATEST).openConnection();
        h.setConnectTimeout(15000);
        h.setReadTimeout(20000);
        h.setRequestProperty("Accept", "application/vnd.github+json");
        h.setRequestProperty("User-Agent", "WidgetsAyatHadis");
        try {
            if (h.getResponseCode() != 200) throw new IOException("HTTP " + h.getResponseCode());
            try (InputStream in = h.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] b = new byte[8192];
                int n;
                while ((n = in.read(b)) > 0) out.write(b, 0, n);
                return out.toString("UTF-8");
            }
        } finally {
            h.disconnect();
        }
    }

    /** Periksa di latar; hasil (Info atau null, atau pesan galat) dikirim ke utas utama. */
    public static void check(Context c, Consumer<Object> done) {
        Context app = c.getApplicationContext();
        new Thread(() -> {
            Object res;
            try {
                Updater.Info i = Updater.parse(httpGet());
                Prefs.put(app, "last_update_check", System.currentTimeMillis());
                res = i != null && Updater.compare(i.version, versionName(app)) > 0 ? i : null;
                available = (Updater.Info) res;
            } catch (Exception e) {
                res = e.getMessage() == null ? "Gagal memeriksa." : e.getMessage();
            }
            Object r = res;
            UI.post(() -> done.accept(r));
        }, "update-check").start();
    }

    /** Pemeriksaan otomatis saat aplikasi dibuka, paling sering sekali per 12 jam. */
    public static void autoCheck(Activity a, Runnable onFound) {
        if (!Prefs.b(a, "auto_update", true)) return;
        if (System.currentTimeMillis() - Prefs.l(a, "last_update_check", 0) < 12 * 3600_000L) return;
        check(a, r -> { if (r instanceof Updater.Info && !a.isFinishing()) onFound.run(); });
    }

    public static void showDialog(Activity a, Updater.Info i) {
        String notes = Updater.cleanNotes(i.notes);
        Ui.dialog(a).setTitle("Pembaruan " + i.version + " tersedia")
                .setMessage("Terpasang: " + versionName(a) + "\n\n" + (notes.isEmpty() ? "(tanpa catatan)" : notes))
                .setPositiveButton("Perbarui", (d, w) -> download(a, i))
                .setNegativeButton("Nanti", null).show();
    }

    static void download(Activity a, Updater.Info i) {
        if (i.sha256.isEmpty()) {
            Ui.toastLong(a, "Rilis tanpa sha256, pembaruan dibatalkan demi keamanan.");
            return;
        }
        if (!a.getPackageManager().canRequestPackageInstalls()) {
            Ui.toastLong(a, "Izinkan pemasangan dari aplikasi ini, lalu ketuk Perbarui lagi.");
            a.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + a.getPackageName())));
            return;
        }
        ProgressBar bar = new ProgressBar(a, null, android.R.attr.progressBarStyleHorizontal);
        bar.setIndeterminate(i.size <= 0);
        bar.setMax(100);
        int p = Ui.dp(a, 24);
        bar.setPadding(p, p, p, p);
        AlertDialog dlg = Ui.dialog(a).setTitle("Mengunduh " + i.version).setView(bar).setCancelable(false).show();
        new Thread(() -> {
            String err = null;
            File f = new File(FileShareProvider.dir(a, "update"), "update-" + i.version.replaceAll("[^0-9A-Za-z.]", "") + ".apk");
            try {
                HttpURLConnection h = (HttpURLConnection) new URL(i.apkUrl).openConnection();
                h.setConnectTimeout(15000);
                h.setReadTimeout(30000);
                h.setRequestProperty("User-Agent", "WidgetsAyatHadis");
                try (InputStream in = h.getInputStream(); FileOutputStream out = new FileOutputStream(f)) {
                    byte[] b = new byte[65536];
                    long got = 0;
                    int n;
                    while ((n = in.read(b)) > 0) {
                        out.write(b, 0, n);
                        got += n;
                        if (i.size > 0) { int pc = (int) (got * 100 / i.size); UI.post(() -> bar.setProgress(pc)); }
                    }
                } finally { h.disconnect(); }
                if (!Updater.sha256(f).equalsIgnoreCase(i.sha256)) {
                    f.delete();
                    err = "Berkas unduhan tidak cocok dengan sha256 rilis. Dibatalkan.";
                }
            } catch (Exception e) {
                err = "Gagal mengunduh: " + e.getMessage();
            }
            String e2 = err;
            UI.post(() -> {
                try { dlg.dismiss(); } catch (Exception ignored) {}
                if (e2 != null) { Ui.toastLong(a, e2); return; }
                Intent in = new Intent(Intent.ACTION_VIEW)
                        .setDataAndType(FileShareProvider.uri("update", f.getName()), "application/vnd.android.package-archive")
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
                try { a.startActivity(in); } catch (Exception ex) { Ui.toastLong(a, "Tidak bisa membuka pemasang."); }
            });
        }, "update-download").start();
    }
}
