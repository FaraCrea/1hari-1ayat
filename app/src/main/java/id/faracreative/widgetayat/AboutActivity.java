package id.faracreative.widgetayat;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/** Tentang aplikasi, sumber data, metode verifikasi, dan lisensi huruf. */
public class AboutActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        Ui.theme(this);
        super.onCreate(b);
        Ui.Pal p = Ui.pal(this);
        LinearLayout c = Ui.page(this, "Tentang");

        LinearLayout hero = Ui.vbox(this);
        hero.setGravity(Gravity.CENTER_HORIZONTAL);
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.mipmap.ic_launcher);
        hero.addView(logo, new LinearLayout.LayoutParams(Ui.dp(this, 84), Ui.dp(this, 84)));
        TextView name = Ui.title(this, getString(R.string.app_name), 22);
        name.setGravity(Gravity.CENTER);
        hero.addView(name, Ui.lp(this, 10));
        TextView ver = Ui.caption(this, "Versi " + Updates.versionName(this) + "  ·  Fara Creative");
        ver.setGravity(Gravity.CENTER);
        hero.addView(ver, Ui.lp(this, 4));
        TextView tag = Ui.body(this, "Satu ayat atau hadis sahih di layar utama, berganti otomatis.");
        tag.setGravity(Gravity.CENTER);
        hero.addView(tag, Ui.lp(this, 8));
        c.addView(hero, Ui.lp(this, 8));

        int ayat = 0, hadis = 0;
        for (Quotes.Quote q : Store.all(this)) { if (q.ayat) ayat++; else hadis++; }
        LinearLayout stats = Ui.hbox(this);
        stats.addView(stat(String.valueOf(ayat), "ayat"), Ui.weight(1, 0, this));
        stats.addView(stat(String.valueOf(hadis), "hadis sahih"), Ui.weight(1, 10, this));
        c.addView(stats, Ui.lp(this, 18));

        block(c, "Sumber data", "• Ayat: terjemah Kemenag RI dan teks Arab Uthmani, lewat equran.id.\n• Hadis: HadeethEnc.com (terjemah Indonesia, penjelasan, dan derajat), versi data 24 Oktober 2026, tidak diubah isinya.\n• Pembanding teks hadis: korpus hadith-api (fawazahmed0) untuk Sahih al-Bukhari, Sahih Muslim, dan empat Sunan.\n\nSemua data ada di dalam aplikasi; internet hanya dipakai untuk memeriksa pembaruan.");
        block(c, "Metode verifikasi hadis", "Hanya hadis berderajat Sahih. Setiap hadis dicocokkan teks Arabnya dengan korpus independen: harus ditemukan di Sahih al-Bukhari atau Sahih Muslim. Hadis dari Sunan (Tirmidzi, Abu Daud, Nasa'i, Ibnu Majah) hanya dipakai bila Al-Albani menilainya Sahih. Nomor rujukan dikoreksi mengikuti korpus. Yang tidak bisa diverifikasi dibuang. Dasar tiap hadis tertulis di layar penuh. Renungan adalah catatan penulis, bukan bagian dalil. Aplikasi ini bukan pengganti bertanya kepada ahli ilmu.");

        c.addView(Ui.section(this, "Ikuti kami"));
        LinearLayout f = Ui.card(this);
        f.addView(Ui.body(this, "Ayat dan hadis harian di Instagram dan Threads"));
        f.addView(Ui.row(this, R.drawable.ic_link, "Instagram", "@walau.hanya1ayat", v -> Actions.openUrl(this, "https://www.instagram.com/walau.hanya1ayat/")), Ui.lp(this, 6));
        f.addView(Ui.row(this, R.drawable.ic_link, "Threads", "@walau.hanya1ayat", v -> Actions.openUrl(this, "https://www.threads.com/@walau.hanya1ayat")));
        c.addView(f);

        c.addView(Ui.section(this, "Lisensi huruf dan ikon"));
        LinearLayout l = Ui.card(this);
        l.addView(Ui.body(this, "Huruf bawaan (Lora, Nunito Sans, Literata, Amiri, Amiri Quran) berlisensi SIL Open Font License, yang mewajibkan teks lisensinya disertakan. Isinya mengizinkan huruf dipakai dan dibagikan, termasuk di aplikasi berbayar, selama hurufnya tidak dijual tersendiri."));
        l.addView(Ui.row(this, R.drawable.ic_doc, "Lora, Nunito Sans, Literata", "Lihat teks lisensi", v -> showAsset("FONT-LICENSE-OFL.txt")), Ui.lp(this, 6));
        l.addView(Ui.row(this, R.drawable.ic_doc, "Amiri dan Amiri Quran", "Lihat teks lisensi", v -> showAsset("AMIRI-LICENSE-OFL.txt")));
        l.addView(Ui.caption(this, "Ikon: Material Icons oleh Google, Apache License 2.0."), Ui.lp(this, 8));
        c.addView(l);
        TextView by = Ui.caption(this, "Dibuat oleh Fara Creative");
        by.setGravity(Gravity.CENTER);
        c.addView(by, Ui.lp(this, 24));
    }

    private LinearLayout stat(String big, String small) {
        LinearLayout s = Ui.card(this);
        s.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView b = Ui.title(this, big, 26);
        b.setTextColor(Ui.pal(this).accent);
        s.addView(b);
        s.addView(Ui.caption(this, small));
        return s;
    }

    private void block(LinearLayout c, String t, String body) {
        c.addView(Ui.section(this, t));
        LinearLayout card = Ui.card(this);
        TextView tv = Ui.body(this, body);
        tv.setTextIsSelectable(true);
        card.addView(tv);
        c.addView(card);
    }

    private void showAsset(String name) {
        String text;
        try (InputStream in = getAssets().open(name)) {
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] b = new byte[8192];
            int n;
            while ((n = in.read(b)) > 0) o.write(b, 0, n);
            text = o.toString("UTF-8");
        } catch (Exception e) {
            text = "Berkas lisensi tidak ditemukan.";
        }
        TextView tv = Ui.text(this, text, 12, Ui.pal(this).text2, false);
        int p = Ui.dp(this, 20);
        tv.setPadding(p, p, p, p);
        tv.setTextIsSelectable(true);
        android.widget.ScrollView sv = new android.widget.ScrollView(this);
        sv.addView(tv);
        Ui.dialog(this).setTitle("Lisensi huruf").setView(sv).setPositiveButton("Tutup", null).show();
    }
}
