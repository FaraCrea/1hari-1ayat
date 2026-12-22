# Audit 1 Hari 1 Ayat (versi 4.0 → 4.1)

Cara audit: membaca kode setiap layar dan tombol, lalu build APK dan menjalankan 61 uji otomatis. Belum dicoba di HP atau emulator, jadi tampilan nyata perlu dicek di HP.

Tanda: ✅ diperbaiki di 4.1 · ➖ sudah baik, tidak diubah · ⚠️ perlu keputusan atau uji di HP

## A. Sudut pandang pengguna awam

| Layar / tombol | Hambatan di 4.0 | Di 4.1 |
|---|---|---|
| Pembuka | Tombol "Mulai" hanya menutup layar dan meminta izin notifikasi. Langkah terpenting (pasang widget) tidak diarahkan. | ✅ Tombol utama "Pasang widget sekarang", lalu "Nanti saja", lalu "Lihat cara pakai". Izin notifikasi baru diminta saat pengingat dinyalakan. |
| Beranda · kartu widget | Bila widget belum ada, ajakannya biasa saja dan tidak ada jalan keluar bila tombol tidak bekerja di launcher tertentu. | ✅ Kartu bergaris aksen "Langkah 1", tombol "Pasang widget sekarang", dan petunjuk manual. |
| Beranda · angka "putaran ini" | Istilah tidak dimengerti. | ✅ Diganti "sudah tampil". |
| Beranda · tombol "Buka" di kartu kutipan | Ambigu, dan label kecil (11,5 sp). | ✅ "Baca", label 12,5 sp lebih terang. |
| Beranda · "1 widget aktif" | Tidak terlihat bisa diketuk. | ✅ "Ketuk untuk atur tampilan". |
| Pustaka · menu kutipan | Menu (favorit, pasang di widget, bagikan, sembunyikan) hanya lewat tekan lama, tidak akan ditemukan orang awam. | ✅ Tombol ⋮ di setiap kartu. Tekan lama tetap bisa. |
| Pustaka · kolom cari | Tidak ada tombol hapus, keyboard tidak menutup. Hasil kosong hanya "0 kutipan". | ✅ Tombol x, tombol cari di keyboard menutupnya, dan pesan "Tidak ada yang cocok…". |
| Koleksi · pesan kosong | Hanya menyebut layar penuh. | ✅ Menyebut semua cara menyimpan favorit. |
| Atur · panjang halaman | 11 bagian dalam satu gulir, urutan acak. | ✅ Disusun dari yang paling sering dipakai, dengan pintasan topik di atas. |
| Atur · istilah teknis | "Layanan layar aktif… Tanpa polling", "Campur", "Ikuti sistem". | ✅ "Ganti tepat saat layar menyala", "Ayat dan hadis", "Ikuti HP", dan penjelasan dampak tiap pilihan pergantian. |
| Atur · tidak ada tanda tersimpan | Mengubah pilihan tidak memberi tanda apa pun. | ✅ Pesan singkat "Tersimpan" atau penjelasan efeknya. |
| Atur · "Hanya favorit" tanpa favorit | Hanya pesan sekilas. | ✅ Dialog yang menjelaskan widget tetap menampilkan semua kutipan sampai ada favorit. |
| Atur · cadangan | Empat tombol setara (Ekspor teks, Simpan berkas, Impor papan klip, Buka berkas) membingungkan. | ✅ Utama: "Simpan cadangan" dan "Pulihkan". Cara teks di bawahnya dengan penjelasan. |
| Bagikan | Tombol Simpan dan Bagikan ada di paling bawah, harus digulir dulu. | ✅ Tombol menempel di bawah layar. |
| Pengaturan widget saat dipasang (Android 8–11) | Tidak jelas widget sudah siap, tombol Selesai di paling bawah. | ✅ "Widget sudah siap…" dan Selesai menempel di bawah. |
| Tampilan widget | Tidak ada cara kembali ke tampilan awal. | ✅ Tombol "Kembalikan tampilan awal" dengan konfirmasi. |
| Layar penuh (Arab, Latin, terjemah, renungan, penjelasan, dasar; A−/A+, Favorit, Bagikan, Salin, Sembunyikan, Ke widget/Berikutnya) | Jelas. | ➖ |
| Tentang, Tema kutipan | Jelas. | ➖ |

## B. Sudut pandang penguji profesional

| # | Masalah | Dampak | Di 4.1 |
|---|---|---|---|
| 1 | "Kirim contoh sekarang" mengirim sebelum izin notifikasi diberikan (Android 13+). | Ketukan pertama tidak menghasilkan apa-apa, terkesan rusak. | ✅ Minta izin dulu, kirim setelah diizinkan, beri tahu hasilnya. |
| 2 | Izin notifikasi ditolak atau dimatikan di setelan HP: pengingat tetap "aktif" diam-diam. | Pengguna mengira fitur rusak. | ✅ Pesan penolakan dan baris "Notifikasi aplikasi ini mati" yang membuka setelan. |
| 3 | Menyembunyikan kutipan yang sedang tampil di widget tidak menggantinya. | Kutipan yang tidak diinginkan tetap di layar utama. | ✅ Widget langsung diganti. |
| 4 | Beranda dibangun ulang setiap kembali dari layar lain. | Posisi gulir melompat ke atas. | ✅ Posisi gulir dipertahankan. Koleksi dan Pustaka disegarkan tanpa membangun ulang. |
| 5 | Halaman Atur tidak disegarkan setelah kembali dari setelan HP atau Tema. | Status baterai, izin alarm, dan jumlah tema mati terlihat usang. | ✅ Disegarkan saat kembali, posisi gulir tetap. |
| 6 | Ganti tema aplikasi (recreate) dari layar yang dibuka dengan tab tertentu mengembalikan tab lama. | Pindah tab tak terduga. | ✅ Tab dari intent hanya dipakai saat pertama dibuka. |
| 7 | Bagikan gambar atau Simpan bisa diketuk berkali-kali. | Banyak proses render, dialog bagikan muncul ganda. | ✅ Dikunci selama proses. |
| 8 | Izin penyimpanan ditolak (Android 8–9): Simpan diam saja. | Terkesan rusak. | ✅ Pesan penjelasan. |
| 9 | Panduan menyebut tombol notifikasi "Pasang di widget", padahal tombolnya Bagikan. | Panduan tidak cocok dengan aplikasi. | ✅ Teks panduan diperbaiki dan diperbarui. |
| 10 | Pesan galat teknis (mis. "Gagal memeriksa: <exception>"). | Membingungkan orang awam. | ✅ Diganti kalimat yang jelas. |
| 11 | Pembaca layar (TalkBack) tidak tahu pilihan mana yang aktif di tombol segmen dan chip. | Aksesibilitas buruk. | ✅ Status "dipilih" ditambahkan. |
| 12 | Pengingat harian memakai notifikasi kanal "rendah" (tanpa suara), sama seperti 3.3. | Bisa tidak disadari. | ⚠️ Dipertahankan agar tidak berisik, kini disebut jelas "tanpa suara". Bisa diubah bila Ghifa mau. |
| 13 | Belum diuji di HP sungguhan (tidak ada emulator di server). | Tampilan nyata bisa sedikit berbeda. | ⚠️ Perlu dicoba Ghifa. |
| 14 | Izin pemakaian komersial data terjemah Kemenag dan HadeethEnc belum jelas. | Risiko saat dijual. | ⚠️ Keputusan Ghifa sebelum jual. |

Data kutipan: sidik jari sha256 tetap `c0e19dcb…dc9a`, tidak ada ayat atau hadis yang diubah atau ditambah.
