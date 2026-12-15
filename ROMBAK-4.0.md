# Rombak 4.0 (branch `rombak-v4`)

Branch ini merombak tampilan dan fitur aplikasi. Belum digabung ke `main`.

## Yang tidak berubah

- `app/src/main/res/raw/quotes.txt` sama persis dengan versi 3.3 (SHA-256 `c0e19dcb…62dc9a`). `tools/build-apk.sh` dan `RombakTest` gagal bila berkas ini berubah.
- Logika inti versi 3.3 dipakai apa adanya: `Quotes` (pemilihan kutipan), `Trigger` (kapan berganti), `TimeRules`, `Fit`, `Updater`. Semua uji lama tetap lulus.
- Kunci pengaturan, favorit, sembunyi, tema, dan format cadangan tetap, jadi pengguna 3.x tidak kehilangan data saat memperbarui (asal ditandatangani kunci rilis yang sama).

## Yang baru

Lihat `release/catatan-4.0.txt`. Berkas Java baru: `MainActivity` (4 tab), `Ui` (sistem desain), `Engine`, `Store`, `Widgets`, `ShareRenderer`, `Prefs`, `Actions`, `WelcomeActivity`, `AppearanceActivity`, `ActionReceiver`, `QuoteAdapter`.

Ikon: Material Icons (Google, Apache 2.0). Huruf tambahan: Amiri Quran dan Amiri (OFL, lisensi di `assets/AMIRI-LICENSE-OFL.txt`).

## Uji

- 61 uji JVM lulus (54 uji lama + 7 uji baru di `RombakTest`): `./gradlew test`.
- APK berhasil dibangun dan ditandatangani dengan kunci uji.
- **Belum diuji di HP atau emulator.** Periksa sebelum rilis: pasang widget, ubah ukuran widget, ganti tema, layar penuh, bagikan gambar, pengingat harian, cadangan berkas, pembaruan.

## Build

Biasa: `./gradlew assembleRelease` (kunci rilis dibaca dari `../WidgetAyat_KEYSTORE/keystore.properties`, sama seperti 3.3).

Tanpa Android Studio: `FRAMEWORK=android.jar CP=android.jar KS=kunci.jks KS_PASS=… KS_ALIAS=… tools/build-apk.sh keluar.apk`.
