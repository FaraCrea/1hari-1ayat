package id.faracreative.widgetayat;

import android.app.Activity;
import android.os.Bundle;
import android.widget.LinearLayout;

/** Cara pakai. */
public class HelpActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        Ui.theme(this);
        super.onCreate(b);
        LinearLayout c = Ui.page(this, "Cara pakai");
        String app = getString(R.string.app_name);
        item(c, "1. Pasang widget", "Tekan lama layar utama → Widget → \"" + app + "\", atau pakai tombol di bawah. Besarkan widget dengan menahan lalu menarik sudutnya: makin besar, makin panjang kutipan yang muat utuh. Widget yang terlalu kecil memotong teks dengan \"…\".");
        c.addView(Ui.button(this, "Tambah widget ke layar utama", 0, v -> Widgets.requestPin(this)), Ui.lp(this, 10));
        item(c, "2. Kapan kutipan berganti", "Pilih di Atur → Kapan kutipan berganti: setiap layar menyala, setiap HP dibuka kuncinya, tiap 1/3/6/12 jam, atau tiap hari baru. Mode layar memakai layanan kecil dengan notifikasi minimal; mode jam dan harian tanpa layanan, paling hemat baterai. Kutipan memakai putaran acak: semua tampil sekali dulu sebelum ada yang berulang. Ketuk ikon ↻ di pojok widget untuk ganti kapan saja.");
        item(c, "3. Ketuk widget", "Atur di pengaturan atau per widget: ganti kutipan, buka layar penuh (bawaan), buka aplikasi, atau tanpa aksi. Tekan lama widget lalu pilih Setelan (bila launcher mendukung) untuk mengatur satu widget saja.");
        item(c, "4. Layar penuh", "Menampilkan teks Arab, Latin (ayat), terjemah, sumber, penjelasan hadis, dan dasar verifikasinya. Tombol: Favorit ♡, Bagikan (teks atau gambar), Salin, Sembunyikan (kutipan itu tidak muncul lagi), dan Berikutnya. A− dan A+ mengubah ukuran teks.");
        item(c, "5. Pustaka, favorit, tema, dan waktu", "Tab Pustaka berisi semua kutipan: cari kata, saring ayat/hadis dan tema. Ketuk kutipan untuk membaca, atau ketuk ⋮ untuk simpan ke favorit, pasang di widget, bagikan, salin, atau sembunyikan. Tab Koleksi berisi favorit, riwayat, dan kutipan yang disembunyikan. Favorit bisa diutamakan atau dijadikan satu-satunya sumber. Tema bisa dimatikan satu per satu. \"Sesuaikan dengan waktu dan hari\" mengutamakan tema pagi/siang/sore/malam, dan kutipan khusus di hari Jumat, Senin-Kamis, Ramadan, serta 1-10 Zulhijah (kalender Hijriah perkiraan Umm al-Qura, bisa digeser ±2 hari agar sama dengan kalender setempat).");
        item(c, "6. Mode tenang dan pengingat", "Mode tenang menghentikan pergantian otomatis pada jam tidur dan meredupkan layar penuh. Pengingat harian (opsional) mengganti kutipan widget pada jam pilihanmu lalu mengirimnya sebagai notifikasi tanpa suara, lengkap dengan tombol Favorit dan Bagikan. Ketuk \"Coba kirim contoh sekarang\" untuk mengujinya.");
        item(c, "7. Agar tidak dimatikan sistem", "Set baterai aplikasi ke \"Tidak dibatasi\". Di Samsung: Baterai → Batas penggunaan di latar belakang → jangan masukkan aplikasi ini ke daftar tidur. Di Xiaomi/Oppo/Vivo aktifkan juga \"Mulai otomatis\".");
        c.addView(Ui.button(this, "Buka pengaturan baterai", 1, v -> Actions.batterySettings(this)), Ui.lp(this, 10));
        item(c, "8. Pembaruan dan cadangan", "Aplikasi memeriksa pembaruan saat dibuka (bisa dimatikan). Di Atur → Cadangan data, ketuk Simpan cadangan untuk menyimpan favorit dan pengaturan sebagai berkas, lalu Pulihkan di HP baru. Bisa juga lewat teks: Salin sebagai teks, kirim ke chat sendiri, lalu Tempel teks.");
        c.addView(Ui.button(this, "Mengerti", 0, v -> finish()), Ui.lp(this, 24));
    }

    private void item(LinearLayout c, String t, String body) {
        LinearLayout card = Ui.card(this);
        card.addView(Ui.text(this, t, 16, Ui.pal(this).text, true));
        card.addView(Ui.body(this, body), Ui.lp(this, 6));
        c.addView(card, Ui.lp(this, 12));
    }
}
