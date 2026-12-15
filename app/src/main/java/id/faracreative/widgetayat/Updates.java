package id.faracreative.widgetayat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.ProgressBar;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Pembaruan dari GitHub Releases (repo publik, tanpa token di app). Pemeriksaan hanya saat app dibuka (maks sekali per
 * 12 jam bila otomatis) atau lewat tombol; tanpa service dan tanpa polling. APK diverifikasi sha256 sebelum dipasang.
 */
final class Updates {
    static final long AUTO_INTERVAL_MS = 12L * 3600_000L;

    /** Pembaruan terbaru yang diketahui dan lebih baru dari yang terpasang (null bila tidak ada). */
    static volatile Updater.Info available;

    private static final Handler UI = new Handler(Looper.getMainLooper());

    interface Listener {
        void onResult(Updater.Info newer, String error);
    }

    private Updates() {
    }

    static String versionName(Context c) {
        try {
            return c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            return "?";
        }
    }

    @SuppressWarnings("deprecation")
    static long versionCode(Context c) {
        try {
            return c.getPackageManager().getPackageInfo(c.getPackageName(), 0).getLongVersionCode();
        } catch (PackageManager.NameNotFoundException e) {
            return 0;
        }
    }

    /** Periksa otomatis bila diizinkan dan sudah lewat 12 jam. */
    static void autoCheck(Context c, Listener l) {
        if (!Settings.autoUpdate(c)) return;
        long now = System.currentTimeMillis();
        if (now - Settings.lastUpdateCheck(c) < AUTO_INTERVAL_MS) return;
        check(c, l);
    }

    /** Periksa sekarang di thread latar; hasil dikirim ke thread utama. */
    static void check(Context c, Listener l) {
        Context app = c.getApplicationContext();
        new Thread(() -> {
            Updater.Info newer = null;
            String err = null;
            try {
                String json = httpGet(Updater.API_LATEST);
                Updater.Info i = Updater.parse(json);
                Settings.setLastUpdateCheck(app, System.currentTimeMillis());
                if (i != null && Updater.compare(i.version, versionName(app)) > 0) newer = i;
            } catch (Exception e) {
                err = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            }
            available = newer;
            final Updater.Info fn = newer;
            final String fe = err;
            UI.post(() -> l.onResult(fn, fe));
        }, "update-check").start();
    }

    private static String httpGet(String url) throws IOException {
        HttpURLConnection h = (HttpURLConnection) new URL(url).openConnection();
        h.setConnectTimeout(15000);
        h.setReadTimeout(20000);
        h.setRequestProperty("Accept", "application/vnd.github+json");
        h.setRequestProperty("User-Agent", "WidgetsAyatHadis");
        try {
            if (h.getResponseCode() != 200) throw new IOException("HTTP " + h.getResponseCode());
            try (InputStream in = h.getInputStream()) {
                java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                return out.toString("UTF-8");
            }
        } finally {
            h.disconnect();
        }
    }

    /** Dialog "pembaruan tersedia" dengan catatan rilis. */
    static void showDialog(Activity a, Updater.Info i) {
        String notes = Updater.cleanNotes(i.notes);
        new AlertDialog.Builder(a)
                .setTitle("Pembaruan " + i.version + " tersedia")
                .setMessage("Terpasang: " + versionName(a) + "\n\n" + (notes.isEmpty() ? "(tanpa catatan)" : notes))
                .setPositiveButton("Perbarui", (d, w) -> download(a, i))
                .setNegativeButton("Nanti", null)
                .show();
    }

    static void download(Activity a, Updater.Info i) {
        if (i.sha256.isEmpty()) {
            Toast.makeText(a, "Rilis tanpa sha256, pembaruan dibatalkan demi keamanan.", Toast.LENGTH_LONG).show();
            return;
        }
        if (!a.getPackageManager().canRequestPackageInstalls()) {
            Toast.makeText(a, "Izinkan pemasangan dari aplikasi ini, lalu ketuk Perbarui lagi.", Toast.LENGTH_LONG)
                    .show();
            a.startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + a.getPackageName())));
            return;
        }
        ProgressBar bar = new ProgressBar(a, null, android.R.attr.progressBarStyleHorizontal);
        bar.setIndeterminate(i.size <= 0);
        bar.setMax(100);
        int pad = Ui.dp(a, 24);
        bar.setPadding(pad, pad, pad, pad);
        AlertDialog dlg = new AlertDialog.Builder(a).setTitle("Mengunduh " + i.version).setView(bar)
                .setCancelable(false).show();
        new Thread(() -> {
            String err = null;
            File out = new File(new File(a.getCacheDir(), "update"), "pembaruan.apk");
            try {
                out.getParentFile().mkdirs();
                HttpURLConnection h = (HttpURLConnection) new URL(i.apkUrl).openConnection();
                h.setConnectTimeout(15000);
                h.setReadTimeout(30000);
                h.setRequestProperty("User-Agent", "WidgetsAyatHadis");
                if (h.getResponseCode() != 200) throw new IOException("HTTP " + h.getResponseCode());
                long total = h.getContentLengthLong() > 0 ? h.getContentLengthLong() : i.size;
                try (InputStream in = h.getInputStream(); OutputStream os = new FileOutputStream(out)) {
                    byte[] buf = new byte[32 * 1024];
                    long got = 0;
                    int n, last = -1;
                    while ((n = in.read(buf)) > 0) {
                        os.write(buf, 0, n);
                        got += n;
                        if (total > 0) {
                            final int pct = (int) (got * 100 / total);
                            if (pct != last) {
                                last = pct;
                                UI.post(() -> bar.setProgress(pct));
                            }
                        }
                    }
                } finally {
                    h.disconnect();
                }
                String sum = Updater.sha256(out);
                if (!sum.equalsIgnoreCase(i.sha256)) {
                    out.delete();
                    throw new IOException("sha256 tidak cocok, berkas dibuang");
                }
            } catch (Exception e) {
                err = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            }
            final String fe = err;
            UI.post(() -> {
                dlg.dismiss();
                if (fe != null) {
                    Toast.makeText(a, "Gagal memperbarui: " + fe, Toast.LENGTH_LONG).show();
                    return;
                }
                Intent in = new Intent(Intent.ACTION_VIEW)
                        .setDataAndType(FileShareProvider.uriFor("update", out.getName()),
                                "application/vnd.android.package-archive")
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                a.startActivity(in);
            });
        }, "update-download").start();
    }
}
