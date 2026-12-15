package id.faracreative.widgetayat;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Calendar;
import java.util.Locale;
import java.util.Map;

/** Layar pengaturan: pratinjau langsung, pergantian, isi, tampilan bawaan, mode tenang, pengingat, bagikan, cadangan. */
public class MainActivity extends Activity {
    private static final int[] QUIET_START = {20, 21, 22, 23, 0};
    private static final int[] QUIET_END = {3, 4, 5, 6};

    private final Appearance ap = new Appearance();
    private AppearanceUi.Preview preview;
    private TextView serviceNote, themeButton, favButton, updateText;
    private View hoursView, quietBox, updateBanner;
    private Switch serviceSwitch;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        copyAppearance(Appearance.load(this, 0));
        setContentView(buildUi());
        Scheduler.apply(this); // service hidup lagi setiap app dibuka
        askNotificationPermission(Settings.needsService(this) && Settings.serviceOn(this));
        if (!Settings.firstRunDone(this)) {
            Settings.setFirstRunDone(this);
            startActivity(new Intent(this, HelpActivity.class));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        copyAppearance(Appearance.load(this, 0));
        preview.render(ap);
        updateLabels();
        showUpdateBanner(Updates.available);
        Updates.autoCheck(this, (newer, error) -> showUpdateBanner(newer));
    }

    private void copyAppearance(Appearance s) {
        ap.theme = s.theme;
        ap.opacity = s.opacity;
        ap.sizeSp = s.sizeSp;
        ap.font = s.font;
        ap.tap = s.tap;
        ap.center = s.center;
        ap.showTag = s.showTag;
        ap.showSrc = s.showSrc;
        ap.arab = s.arab;
    }

    private int dp(float v) {
        return Ui.dp(this, v);
    }

    private static String hh(int h) {
        return String.format(Locale.ROOT, "%02d:00", h);
    }

    private static String[] hourLabels(int[] hours) {
        String[] s = new String[hours.length];
        for (int i = 0; i < hours.length; i++) s[i] = hh(hours[i]);
        return s;
    }

    private static int indexOf(int[] a, int v, int dflt) {
        for (int i = 0; i < a.length; i++) if (a[i] == v) return i;
        return dflt;
    }

    private void changed(boolean repick) {
        if (repick) QuoteManager.change(this);
        WidgetUpdater.refresh(this);
        preview.render(ap);
        updateLabels();
    }

    private void appearanceChanged() {
        ap.save(this, 0);
        WidgetUpdater.refresh(this);
        preview.render(ap);
    }

    private View buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(28), dp(18), dp(36));

        root.addView(Ui.text(this, getString(R.string.app_name), 24, Ui.TEXT, true));
        TextView sub = Ui.text(this, "Versi " + Updates.versionName(this) + "  ·  Fara Creative", 13, Ui.MUTED, false);
        sub.setPadding(0, dp(4), 0, dp(16));
        root.addView(sub);

        // ---- Banner pembaruan
        LinearLayout banner = Ui.card(this);
        updateText = Ui.text(this, "", 14, Ui.TEXT, false);
        banner.addView(updateText);
        banner.addView(Ui.button(this, "Lihat dan perbarui", true, v -> {
            Updater.Info i = Updates.available;
            if (i != null) Updates.showDialog(this, i);
        }), Ui.lp(this, 10));
        banner.setVisibility(View.GONE);
        updateBanner = banner;
        root.addView(banner, Ui.lp(this, 0));

        // ---- Pratinjau
        // Pratinjau menempel di atas (sticky) agar perubahan langsung terlihat saat menggulir pengaturan.
        LinearLayout sticky = new LinearLayout(this);
        sticky.setOrientation(LinearLayout.VERTICAL);
        sticky.setBackgroundColor(Ui.BG);
        sticky.setPadding(dp(18), dp(32), dp(18), dp(8));
        preview = new AppearanceUi.Preview(this);
        sticky.addView(preview.view, Ui.lp(this, 0));
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        half.rightMargin = dp(6);
        row.addView(Ui.button(this, "Ganti sekarang", true, v -> changed(true)), half);
        LinearLayout.LayoutParams half2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        half2.leftMargin = dp(6);
        row.addView(Ui.button(this, "Layar penuh", false,
                v -> startActivity(new Intent(this, QuoteActivity.class))), half2);
        sticky.addView(row, Ui.lp(this, 8));

        // ---- Pergantian
        root.addView(Ui.section(this, "Ganti kutipan"), Ui.lp(this, 24));
        LinearLayout c1 = Ui.card(this);
        c1.addView(Ui.choices(this, new String[]{
                "Setiap layar menyala",
                "Setiap HP dibuka kuncinya",
                "Setiap beberapa jam",
                "Setiap hari baru"
        }, Settings.trigger(this), i -> {
            Settings.setTrigger(this, i);
            Scheduler.apply(this);
            syncTriggerUi();
        }));
        hoursView = Ui.segmented(this, new String[]{"1 jam", "3 jam", "6 jam", "12 jam"}, Settings.hoursIndex(this), i -> {
            Settings.setHoursIndex(this, i);
            Scheduler.apply(this);
        });
        c1.addView(hoursView, Ui.lp(this, 6));
        c1.addView(Ui.divider(this));
        serviceSwitch = Ui.switchRow(this, "Layanan layar aktif", Settings.serviceOn(this), on -> {
            Settings.setServiceOn(this, on);
            Scheduler.apply(this);
            if (on) askNotificationPermission(true);
        });
        c1.addView(serviceSwitch);
        serviceNote = Ui.text(this, "", 12, Ui.MUTED, false);
        c1.addView(serviceNote);
        root.addView(c1);
        syncTriggerUi();

        // ---- Isi
        root.addView(Ui.section(this, "Isi kutipan"), Ui.lp(this, 24));
        LinearLayout c2 = Ui.card(this);
        c2.addView(Ui.labelBlock(this, "Jenis", null));
        c2.addView(Ui.segmented(this, new String[]{"Campur", "Ayat saja", "Hadis saja"}, Settings.kind(this), i -> {
            Settings.setKind(this, i);
            changed(true);
        }), Ui.lp(this, 8));
        c2.addView(Ui.divider(this));
        themeButton = Ui.text(this, "", 15, Ui.GOLD, true);
        themeButton.setOnClickListener(v -> startActivity(new Intent(this, ThemesActivity.class)));
        c2.addView(themeButton);
        c2.addView(Ui.text(this, "Matikan tema yang tidak ingin ditampilkan.", 12, Ui.MUTED, false));
        c2.addView(Ui.divider(this));
        c2.addView(Ui.switchRow(this, "Sesuaikan dengan waktu dan hari", Settings.timeAware(this),
                on -> Settings.setTimeAware(this, on)));
        c2.addView(Ui.text(this, "Pagi, siang, sore, malam punya tema berbeda. Khusus Jumat, Senin-Kamis, Ramadan, "
                + "dan 1-10 Zulhijah.", 12, Ui.MUTED, false));
        c2.addView(Ui.divider(this));
        c2.addView(Ui.labelBlock(this, "Favorit", "Simpan dengan tombol ♡ di layar penuh."));
        c2.addView(Ui.segmented(this, new String[]{"Biasa", "Lebih sering", "Hanya favorit"}, Settings.favMode(this), i -> {
            Settings.setFavMode(this, i);
            changed(true);
        }), Ui.lp(this, 8));
        favButton = Ui.text(this, "", 15, Ui.GOLD, true);
        favButton.setPadding(0, dp(12), 0, dp(2));
        favButton.setOnClickListener(v -> startActivity(new Intent(this, FavoritesActivity.class)));
        c2.addView(favButton);
        c2.addView(Ui.divider(this));
        c2.addView(Ui.switchRow(this, "Tampilkan teks Latin ayat di layar penuh", Settings.latin(this),
                on -> Settings.setLatin(this, on)));
        root.addView(c2);

        // ---- Tampilan bawaan
        root.addView(Ui.section(this, "Bawaan semua widget"), Ui.lp(this, 24));
        root.addView(Ui.text(this, "Berlaku untuk widget yang belum diatur sendiri. Untuk satu widget saja: tekan lama "
                + "widget → Setelan.", 12, Ui.MUTED, false), Ui.lp(this, 0));
        root.addView(AppearanceUi.build(this, ap, this::appearanceChanged), Ui.lp(this, 8));

        // ---- Mode tenang
        root.addView(Ui.section(this, "Mode tenang malam"), Ui.lp(this, 24));
        LinearLayout c4 = Ui.card(this);
        c4.addView(Ui.switchRow(this, "Aktifkan jam tidur", Settings.quietOn(this), on -> {
            Settings.setQuietOn(this, on);
            quietBox.setVisibility(on ? View.VISIBLE : View.GONE);
        }));
        c4.addView(Ui.text(this, "Selama jam tidur kutipan tidak berganti sendiri, dan layar penuh dibuat redup "
                + "dengan warna lembut agar tidak menyilaukan.", 12, Ui.MUTED, false));
        LinearLayout qb = new LinearLayout(this);
        qb.setOrientation(LinearLayout.VERTICAL);
        qb.addView(Ui.labelBlock(this, "Mulai", null), Ui.lp(this, 12));
        qb.addView(Ui.segmented(this, hourLabels(QUIET_START), indexOf(QUIET_START, Settings.quietStart(this), 2),
                i -> Settings.setQuietStart(this, QUIET_START[i])), Ui.lp(this, 6));
        qb.addView(Ui.labelBlock(this, "Selesai", null), Ui.lp(this, 12));
        qb.addView(Ui.segmented(this, hourLabels(QUIET_END), indexOf(QUIET_END, Settings.quietEnd(this), 1),
                i -> Settings.setQuietEnd(this, QUIET_END[i])), Ui.lp(this, 6));
        quietBox = qb;
        quietBox.setVisibility(Settings.quietOn(this) ? View.VISIBLE : View.GONE);
        c4.addView(quietBox);
        root.addView(c4);

        // ---- Pengingat harian
        root.addView(Ui.section(this, "Pengingat harian"), Ui.lp(this, 24));
        LinearLayout c5 = Ui.card(this);
        LinearLayout[] dailyBox = new LinearLayout[1];
        c5.addView(Ui.switchRow(this, "Kirim satu kutipan sebagai notifikasi", Settings.dailyOn(this), on -> {
            Settings.setDailyOn(this, on);
            dailyBox[0].setVisibility(on ? View.VISIBLE : View.GONE);
            if (on) askNotificationPermission(true);
            Scheduler.apply(this);
        }));
        c5.addView(Ui.text(this, "Opsional, bawaan mati. Memakai alarm hemat baterai pada jam pilihan.", 12, Ui.MUTED,
                false));
        dailyBox[0] = new LinearLayout(this);
        dailyBox[0].setOrientation(LinearLayout.VERTICAL);
        dailyBox[0].addView(Ui.labelBlock(this, "Jam", null), Ui.lp(this, 12));
        dailyBox[0].addView(Ui.pickRow(this, "Jam pengingat", hourLabels(Settings.DAILY_HOURS),
                indexOf(Settings.DAILY_HOURS, Settings.dailyHour(this), 1), i -> {
                    Settings.setDailyHour(this, Settings.DAILY_HOURS[i]);
                    Scheduler.apply(this);
                }), Ui.lp(this, 6));
        dailyBox[0].setVisibility(Settings.dailyOn(this) ? View.VISIBLE : View.GONE);
        c5.addView(dailyBox[0]);
        root.addView(c5);

        // ---- Bagikan
        root.addView(Ui.section(this, "Bagikan"), Ui.lp(this, 24));
        LinearLayout c6 = Ui.card(this);
        c6.addView(Ui.choices(this, new String[]{
                "Tanya setiap kali (teks atau gambar)",
                "Selalu teks saja",
                "Selalu dengan gambar"
        }, Settings.shareMode(this), i -> Settings.setShareMode(this, i)));
        c6.addView(Ui.text(this, "Gambar berukuran 4:5 dengan empat pilihan latar, siap untuk Instagram dan Threads.", 12,
                Ui.MUTED, false));
        root.addView(c6);

        // ---- Cadangan
        root.addView(Ui.section(this, "Cadangan"), Ui.lp(this, 24));
        LinearLayout c7 = Ui.card(this);
        LinearLayout brow = new LinearLayout(this);
        brow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams b1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        b1.rightMargin = dp(6);
        brow.addView(Ui.button(this, "Ekspor", false, v -> exportBackup()), b1);
        LinearLayout.LayoutParams b2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        b2.leftMargin = dp(6);
        brow.addView(Ui.button(this, "Impor dari papan klip", false, v -> importBackup()), b2);
        c7.addView(brow);
        c7.addView(Ui.text(this, "Favorit, kutipan disembunyikan, tema, dan pengaturan disalin sebagai teks. Simpan teksnya "
                + "di catatan atau kirim ke diri sendiri.", 12, Ui.MUTED, false), Ui.lp(this, 8));
        root.addView(c7);

        // ---- Pembaruan
        root.addView(Ui.section(this, "Pembaruan"), Ui.lp(this, 24));
        LinearLayout c8 = Ui.card(this);
        c8.addView(Ui.switchRow(this, "Periksa pembaruan otomatis", Settings.autoUpdate(this),
                on -> Settings.setAutoUpdate(this, on)));
        c8.addView(Ui.text(this, "Hanya saat aplikasi dibuka, paling sering sekali per 12 jam. Tanpa layanan latar.", 12,
                Ui.MUTED, false));
        c8.addView(Ui.button(this, "Periksa sekarang", false, v -> checkNow()), Ui.lp(this, 10));
        root.addView(c8);

        // ---- Bantuan
        root.addView(Ui.section(this, "Bantuan"), Ui.lp(this, 24));
        LinearLayout c9 = Ui.card(this);
        LinearLayout hrow = new LinearLayout(this);
        hrow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams h1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        h1.rightMargin = dp(6);
        hrow.addView(Ui.button(this, "Cara pakai", true, v -> startActivity(new Intent(this, HelpActivity.class))), h1);
        LinearLayout.LayoutParams h2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        h2.leftMargin = dp(6);
        hrow.addView(Ui.button(this, "Tentang", false, v -> startActivity(new Intent(this, AboutActivity.class))), h2);
        c9.addView(hrow);
        root.addView(c9);

        // ---- Pustaka
        root.addView(Ui.section(this, "Pustaka"), Ui.lp(this, 24));
        LinearLayout lib = Ui.card(this);
        int[] n = libraryCounts();
        lib.addView(Ui.text(this, n[0] + " ayat  ·  " + n[1] + " hadis sahih", 17, Ui.TEXT, true));
        TextView libInfo = Ui.text(this, "Ayat: terjemah Kemenag RI dengan teks Arab dan Latin.\n"
                + "Hadis: HadeethEnc, setiap hadis dicocokkan teks Arabnya ke Sahih al-Bukhari atau Sahih Muslim "
                + "(Sunan hanya bila dinilai Sahih oleh Al-Albani).\n"
                + "Tiap kutipan punya sumber, dasar verifikasi, dan renungan singkat. Semua data ada di dalam aplikasi; "
                + "internet hanya dipakai untuk memeriksa pembaruan.", 12, Ui.MUTED, false);
        libInfo.setLineSpacing(0, 1.2f);
        libInfo.setPadding(0, dp(8), 0, 0);
        lib.addView(libInfo);
        lib.addView(Ui.button(this, "Kelola tema", false, v -> startActivity(new Intent(this, ThemesActivity.class))),
                Ui.lp(this, 12));
        root.addView(lib);

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(Ui.BG);
        sv.setFillViewport(true);
        sv.addView(root, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(Ui.BG);
        page.addView(sticky, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        page.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        return page;
    }

    private void updateLabels() {
        if (themeButton == null) return;
        int total = QuoteManager.tagCounts(this).size();
        int off = Settings.blockedTags(this).size();
        themeButton.setText("Tema kutipan: " + Math.max(0, total - off) + " dari " + total + " aktif  ›");
        favButton.setText("Favorit " + Settings.favs(this).size() + " · Disembunyikan "
                + Settings.hidden(this).size() + "  ›");
    }

    private void syncTriggerUi() {
        boolean screen = Settings.needsService(this);
        hoursView.setVisibility(Settings.trigger(this) == Trigger.HOURS ? View.VISIBLE : View.GONE);
        serviceSwitch.setEnabled(screen);
        serviceNote.setText(screen
                ? "Layanan kecil dengan notifikasi minimal, hanya mendengarkan layar menyala. Tanpa polling."
                : "Tidak dipakai pada mode ini: pergantian lewat alarm hemat baterai.");
    }

    private void showUpdateBanner(Updater.Info i) {
        if (updateBanner == null) return;
        if (i == null) {
            updateBanner.setVisibility(View.GONE);
            return;
        }
        updateText.setText("Pembaruan " + i.version + " tersedia (terpasang " + Updates.versionName(this) + ").");
        updateBanner.setVisibility(View.VISIBLE);
    }

    private void checkNow() {
        Toast.makeText(this, "Memeriksa…", Toast.LENGTH_SHORT).show();
        Updates.check(this, (newer, error) -> {
            showUpdateBanner(newer);
            if (error != null) Toast.makeText(this, "Gagal memeriksa: " + error, Toast.LENGTH_LONG).show();
            else if (newer == null) Toast.makeText(this, "Sudah versi terbaru.", Toast.LENGTH_SHORT).show();
            else Updates.showDialog(this, newer);
        });
    }

    private void exportBackup() {
        String json = Backup.export(this);
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("Cadangan", json));
        Intent i = new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, json);
        startActivity(Intent.createChooser(i, "Simpan cadangan"));
        Toast.makeText(this, "Cadangan juga disalin ke papan klip.", Toast.LENGTH_SHORT).show();
    }

    private void importBackup() {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        CharSequence text = null;
        if (cm.hasPrimaryClip() && cm.getPrimaryClip().getItemCount() > 0) {
            text = cm.getPrimaryClip().getItemAt(0).coerceToText(this);
        }
        if (text == null || text.length() == 0) {
            Toast.makeText(this, "Papan klip kosong. Salin teks cadangan dulu.", Toast.LENGTH_LONG).show();
            return;
        }
        final String s = text.toString();
        new AlertDialog.Builder(this).setTitle("Impor cadangan")
                .setMessage("Favorit dan kutipan disembunyikan digabung; pengaturan lain ditimpa. Lanjutkan?")
                .setPositiveButton("Impor", (d, w) -> {
                    try {
                        String msg = Backup.importFrom(this, s);
                        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                        recreate();
                        WidgetUpdater.refresh(this);
                        Scheduler.apply(this);
                    } catch (IllegalArgumentException e) {
                        Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Batal", null).show();
    }

    private int[] libraryCounts() {
        int a = 0, h = 0;
        for (Map.Entry<String, int[]> e : QuoteManager.tagCounts(this).entrySet()) {
            a += e.getValue()[0];
            h += e.getValue()[1];
        }
        return new int[]{a, h};
    }

    private void askNotificationPermission(boolean needed) {
        if (needed && Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }
}
