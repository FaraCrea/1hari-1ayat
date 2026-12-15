package id.faracreative.widgetayat;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** Cara pakai: langkah-langkah singkat. Dibuka otomatis sekali pada pemakaian pertama dan dari menu pengaturan. */
public class HelpActivity extends Activity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Ui.BG);
        getWindow().setNavigationBarColor(Ui.BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(Ui.dp(this, 18), Ui.dp(this, 28), Ui.dp(this, 18), Ui.dp(this, 32));
        root.addView(Ui.text(this, "Cara pakai", 26, Ui.TEXT, true));
        root.addView(Ui.text(this, "Satu ayat atau hadis sahih di layar utama, berganti otomatis.", 13, Ui.MUTED, false),
                Ui.lp(this, 4));

        root.addView(Ui.button(this, "Tambah widget ke layar utama", true, v -> pin()), Ui.lp(this, 18));

        step(root, "1. Pasang widget",
                "Tekan lama layar utama → Widget → \"Widgets 1 Hari 1 Ayat & Hadis\", atau pakai tombol di atas. "
                        + "Besarkan widget dengan menahan lalu menarik sudutnya: makin besar, makin panjang kutipan yang muat "
                        + "utuh. Widget yang terlalu kecil memotong teks dengan \"…\" (ukuran huruf tidak berubah).");
        step(root, "2. Kapan kutipan berganti",
                "Pilih di pengaturan: setiap layar menyala, setiap HP dibuka kuncinya, tiap 1/3/6/12 jam, atau tiap hari "
                        + "baru. Mode layar memakai layanan kecil dengan notifikasi minimal; mode jam dan harian tanpa "
                        + "layanan, paling hemat baterai. Kutipan memakai putaran acak: semua tampil sekali dulu sebelum "
                        + "ada yang berulang.");
        step(root, "3. Ketuk widget",
                "Atur di pengaturan atau per widget: ganti kutipan, buka layar penuh (bawaan), buka aplikasi, atau tanpa aksi. "
                        + "Tekan lama widget lalu pilih Setelan (bila launcher mendukung) untuk mengatur satu widget saja.");
        step(root, "4. Layar penuh",
                "Menampilkan teks Arab, Latin (ayat), terjemah, sumber, penjelasan hadis, dan dasar verifikasinya. Tombol: "
                        + "Favorit ♡, Bagikan (teks atau gambar), Salin, Sembunyikan (kutipan itu tidak muncul lagi), dan "
                        + "Berikutnya.");
        step(root, "5. Favorit, tema, dan waktu",
                "Favorit bisa diutamakan atau dijadikan satu-satunya sumber. Tema bisa dimatikan satu per satu. \"Sesuaikan "
                        + "dengan waktu\" mengutamakan tema pagi/siang/sore/malam, dan kutipan khusus di hari Jumat, "
                        + "Senin-Kamis, Ramadan, serta 1-10 Zulhijah (kalender Hijriah perkiraan Umm al-Qura).");
        step(root, "6. Mode tenang dan pengingat",
                "Mode tenang menghentikan pergantian otomatis pada jam tidur dan meredupkan layar penuh. Pengingat harian "
                        + "(opsional) mengirim satu kutipan sebagai notifikasi pada jam pilihanmu.");
        step(root, "7. Agar tidak dimatikan sistem",
                "Set baterai aplikasi ke \"Tanpa batas\". Di Samsung: Baterai → Batas penggunaan di latar belakang → "
                        + "jangan masukkan aplikasi ini ke daftar tidur. Di Xiaomi/Oppo/Vivo aktifkan juga \"Mulai otomatis\".");
        step(root, "8. Pembaruan dan cadangan",
                "Aplikasi memeriksa pembaruan saat dibuka (bisa dimatikan). Cadangkan favorit dan pengaturan "
                        + "lewat Ekspor, pulihkan lewat Impor dari papan klip.");

        root.addView(Ui.button(this, "Buka pengaturan baterai", false, v -> battery()), Ui.lp(this, 20));
        root.addView(Ui.button(this, "Mengerti", true, v -> finish()), Ui.lp(this, 10));

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(Ui.BG);
        sv.addView(root, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(sv);
    }

    private void step(LinearLayout root, String title, String body) {
        LinearLayout card = Ui.card(this);
        card.addView(Ui.text(this, title, 15, Ui.GOLD, true));
        TextView t = Ui.text(this, body, 14, Ui.TEXT, false);
        t.setLineSpacing(0, 1.2f);
        t.setPadding(0, Ui.dp(this, 6), 0, 0);
        card.addView(t);
        root.addView(card, Ui.lp(this, 12));
    }

    private void pin() {
        AppWidgetManager m = getSystemService(AppWidgetManager.class);
        if (m.isRequestPinAppWidgetSupported()) {
            m.requestPinAppWidget(new ComponentName(this, QuoteWidgetProvider.class), null, null);
        } else {
            Toast.makeText(this, "Tekan lama layar utama → Widget → Widgets 1 Hari 1 Ayat & Hadis",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void battery() {
        try {
            startActivity(new Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
        } catch (RuntimeException e) {
            startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    android.net.Uri.parse("package:" + getPackageName())));
        }
    }
}
