package id.faracreative.widgetayat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/** Tentang: nama, versi, pembuat, sumber data, metode verifikasi hadis, lisensi huruf, tautan repo. */
public class AboutActivity extends Activity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Ui.BG);
        getWindow().setNavigationBarColor(Ui.BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(Ui.dp(this, 18), Ui.dp(this, 28), Ui.dp(this, 18), Ui.dp(this, 32));

        root.addView(Ui.text(this, getString(R.string.app_name), 24, Ui.TEXT, true));
        root.addView(Ui.text(this, "Versi " + Updates.versionName(this) + " (" + Updates.versionCode(this) + ")", 14,
                Ui.GOLD, true), Ui.lp(this, 4));
        root.addView(Ui.text(this, "Dibuat oleh Fara Creative", 14, Ui.MUTED, false), Ui.lp(this, 2));

        card(root, "Sumber data",
                "• Ayat: terjemah Kemenag RI dan teks Arab Uthmani, lewat equran.id.\n"
                        + "• Hadis: HadeethEnc.com (terjemah Indonesia, penjelasan, dan derajat), versi data 24 Oktober 2026, tidak diubah isinya.\n"
                        + "• Pembanding teks hadis: korpus hadith-api (fawazahmed0) untuk Sahih al-Bukhari, Sahih Muslim, "
                        + "dan empat Sunan.");
        card(root, "Metode verifikasi hadis",
                "Hanya hadis berderajat Sahih. Setiap hadis dicocokkan teks Arabnya dengan korpus independen: harus ditemukan "
                        + "di Sahih al-Bukhari atau Sahih Muslim. Hadis dari Sunan (Tirmidzi, Abu Daud, Nasa'i, Ibnu Majah) "
                        + "hanya dipakai bila Al-Albani menilainya Sahih. Nomor rujukan dikoreksi mengikuti korpus. Yang tidak "
                        + "bisa diverifikasi dibuang. Dasar tiap hadis tertulis di layar penuh. Aplikasi ini bukan pengganti "
                        + "bertanya kepada ahli ilmu.");
        root.addView(Ui.button(this, "Periksa pembaruan", true, v -> check()), Ui.lp(this, 14));

        LinearLayout follow = Ui.card(this);
        follow.addView(Ui.text(this, "Ikuti kami", 13, Ui.GOLD, true));
        TextView acct = Ui.text(this, "walau.hanya1ayat", 18, Ui.TEXT, true);
        acct.setPadding(0, Ui.dp(this, 6), 0, 0);
        acct.setTextIsSelectable(true);
        follow.addView(acct);
        follow.addView(Ui.text(this, "Ayat dan hadis harian di Instagram dan Threads", 13, Ui.MUTED, false));
        root.addView(follow, Ui.lp(this, 14));
        LinearLayout social = new LinearLayout(this);
        social.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams s1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        s1.rightMargin = Ui.dp(this, 6);
        Button ig = Ui.button(this, "Instagram", false, v -> open("https://www.instagram.com/walau.hanya1ayat/"));
        withIcon(ig, R.drawable.ic_instagram);
        social.addView(ig, s1);
        LinearLayout.LayoutParams s2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        s2.leftMargin = Ui.dp(this, 6);
        Button th = Ui.button(this, "Threads", false, v -> open("https://www.threads.com/@walau.hanya1ayat"));
        withIcon(th, R.drawable.ic_threads);
        social.addView(th, s2);
        root.addView(social, Ui.lp(this, 10));

        TextView lic = Ui.text(this, "Lisensi huruf bawaan (Lora, Nunito Sans, Literata)", 12, Ui.MUTED, false);
        lic.setPadding(Ui.dp(this, 4), Ui.dp(this, 28), 0, 0);
        lic.setPaintFlags(lic.getPaintFlags() | android.graphics.Paint.UNDERLINE_TEXT_FLAG);
        lic.setOnClickListener(v -> license());
        root.addView(lic);
        root.addView(Ui.text(this, "Huruf-huruf ini berlisensi SIL Open Font License, yang mewajibkan teks lisensinya "
                + "disertakan. Isinya mengizinkan huruf dipakai dan dibagikan gratis, termasuk di aplikasi ini.", 11,
                Ui.MUTED, false), Ui.lp(this, 4));

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(Ui.BG);
        sv.addView(root, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(sv);
    }

    private void withIcon(Button b, int res) {
        android.graphics.drawable.Drawable d = getDrawable(res).mutate();
        d.setTint(Ui.GOLD);
        int sz = Ui.dp(this, 20);
        d.setBounds(0, 0, sz, sz);
        b.setCompoundDrawablesRelative(d, null, null, null);
        b.setCompoundDrawablePadding(Ui.dp(this, 10));
    }

    private void open(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (RuntimeException e) {
            Toast.makeText(this, "Tidak ada aplikasi untuk membuka tautan.", Toast.LENGTH_SHORT).show();
        }
    }

    private void card(LinearLayout root, String title, String body) {
        LinearLayout c = Ui.card(this);
        c.addView(Ui.text(this, title, 13, Ui.GOLD, true));
        TextView t = Ui.text(this, body, 14, Ui.TEXT, false);
        t.setLineSpacing(0, 1.2f);
        t.setPadding(0, Ui.dp(this, 6), 0, 0);
        c.addView(t);
        root.addView(c, Ui.lp(this, 14));
    }

    private void license() {
        String text;
        try (InputStream in = getAssets().open("FONT-LICENSE-OFL.txt")) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            text = out.toString("UTF-8");
        } catch (IOException e) {
            text = "Lisensi tidak ditemukan.";
        }
        TextView t = Ui.text(this, text, 11, Ui.TEXT, false);
        t.setPadding(Ui.dp(this, 20), Ui.dp(this, 12), Ui.dp(this, 20), Ui.dp(this, 12));
        ScrollView sv = new ScrollView(this);
        sv.addView(t);
        new AlertDialog.Builder(this).setTitle("Lisensi huruf").setView(sv).setPositiveButton("Tutup", null).show();
    }

    private void check() {
        Toast.makeText(this, "Memeriksa…", Toast.LENGTH_SHORT).show();
        Updates.check(this, (newer, error) -> {
            if (error != null) Toast.makeText(this, "Gagal memeriksa: " + error, Toast.LENGTH_LONG).show();
            else if (newer == null) Toast.makeText(this, "Sudah versi terbaru.", Toast.LENGTH_SHORT).show();
            else Updates.showDialog(this, newer);
        });
    }
}
