package id.faracreative.widgetayat;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Collections;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

/**
 * Format quotes.txt (satu kutipan per baris):
 * {@code jenis|tema|terjemah|sumber|arab|penjelasan|latin|dasar|renungan}. Jenis A = ayat, H = hadis. Kolom arab, penjelasan,
 * latin, dasar boleh kosong. Baris kosong dan berawalan # diabaikan. Baris baru di dalam teks ditulis sebagai {@code \n}.
 * Berkas dibaca sebagai aliran; hanya satu kutipan terpilih yang disimpan di memori.
 * Nomor urut (index) dihitung dari semua baris valid, jadi stabil walau filter berubah.
 */
final class Quotes {
    static final int KIND_MIX = 0;
    static final int KIND_AYAT = 1;
    static final int KIND_HADIS = 2;

    static final int FAV_NORMAL = 0;
    static final int FAV_OFTEN = 1;
    static final int FAV_ONLY = 2;

    static final int FAV_OFTEN_PCT = 40;
    static final int PREFER_PCT = 60;

    static final class Quote {
        final boolean ayat;
        final String tag;
        final String text;
        final String source;
        final String arab;
        final String expl;
        final String latin;
        final String basis;
        final String renungan;
        final int index;

        Quote(boolean ayat, String tag, String text, String source, String arab, String expl, String latin,
              String basis, String renungan, int index) {
            this.ayat = ayat;
            this.tag = tag;
            this.text = text;
            this.source = source;
            this.arab = arab;
            this.expl = expl;
            this.latin = latin;
            this.basis = basis;
            this.renungan = renungan;
            this.index = index;
        }

        /** Beban tampilan di widget, dalam satuan "karakter Latin". Teks Arab lebih lebar dan lebih tinggi. */
        int weight(boolean arabOn) {
            return text.length() + (arabOn ? Math.round(arab.length() * 1.3f) : 0);
        }

        /** Kunci stabil untuk favorit/sembunyi/sudah tampil (tidak bergantung nomor urut). */
        String key() {
            return Integer.toHexString((source + "\u0001" + text).hashCode());
        }

        /** Teks untuk dibagikan: Arab (bila ada), terjemah apa adanya, dan sumber. */
        String shareText() {
            StringBuilder b = new StringBuilder();
            if (!arab.isEmpty()) b.append(arab).append("\n\n");
            b.append(text).append("\n\n— ").append(source);
            return b.toString();
        }

        private String lower;

        /** Teks huruf kecil (tema, terjemah, sumber, renungan) untuk pencarian di Pustaka. */
        String lower() {
            if (lower == null) lower = (tag + " " + text + " " + source + " " + renungan).toLowerCase(Locale.ROOT);
            return lower;
        }

        /** Teks bagikan dengan pilihan: Arab ikut atau tidak, renungan ikut atau tidak (diberi label bukan dalil). */
        String shareText(boolean withArab, boolean withRenungan) {
            StringBuilder b = new StringBuilder();
            if (withArab && !arab.isEmpty()) b.append(arab).append("\n\n");
            b.append(text).append("\n\n— ").append(source);
            if (withRenungan && !renungan.isEmpty()) {
                b.append("\n\nRenungan (catatan penulis, bukan bagian dalil):\n").append(renungan);
            }
            return b.toString();
        }

        /** Label kecil di atas kutipan, mis. "Ayat · Sabar". */
        String header() {
            return (ayat ? "Ayat" : "Hadis") + " · " + tag;
        }
    }

    /** Pilihan pemilihan kutipan. */
    static final class Opts {
        int kind = KIND_MIX;
        int maxWeight = Integer.MAX_VALUE;
        boolean arabOn = false;
        int last = -1;
        Set<String> favs = Collections.emptySet();
        int favMode = FAV_NORMAL;
        String[] prefer = null;      // kata kunci (huruf kecil) yang diutamakan menurut waktu/hari
        Set<String> seen = Collections.emptySet();     // kunci yang sudah tampil pada putaran ini
        Set<String> hidden = Collections.emptySet();   // kunci yang disembunyikan pengguna
        Set<String> blockedTags = Collections.emptySet(); // tema yang dimatikan pengguna
        /** Keluaran: true bila semua kutipan layak sudah tampil; pemanggil mengosongkan {@code seen} lalu memilih lagi. */
        boolean exhausted = false;
    }

    private Quotes() {
    }

    private static String unescape(String s) {
        return s.replace("\\n", "\n").trim();
    }

    /** Baris valid menjadi Quote, selain itu null (kosong, komentar, atau kurang dari 4 kolom). */
    static Quote parse(String line, int index) {
        if (line == null || line.isEmpty() || line.charAt(0) == '#') return null;
        String[] p = line.split("\\|", 9);
        if (p.length < 4) return null;
        return new Quote("A".equals(p[0]), p[1].trim(), unescape(p[2]), unescape(p[3]),
                p.length > 4 ? unescape(p[4]) : "", p.length > 5 ? unescape(p[5]) : "",
                p.length > 6 ? unescape(p[6]) : "", p.length > 7 ? unescape(p[7]) : "", p.length > 8 ? unescape(p[8]) : "", index);
    }

    private static boolean matches(Quote q, int kind) {
        return kind == KIND_MIX || (kind == KIND_AYAT ? q.ayat : !q.ayat);
    }

    private static boolean preferred(Quote q, String[] prefer) {
        if (prefer == null) return false;
        String t = (q.tag + " " + q.text).toLowerCase(Locale.ROOT);
        for (String k : prefer) if (t.contains(k)) return true;
        return false;
    }

    /** Penampung acak satu elemen (reservoir) per jenis. */
    private static final class Bucket {
        Quote fit, loose, any;
        int nFit, nLoose;
    }

    private static final class Res {
        Quote q;
        int n;

        void offer(Quote c, Random rnd) {
            n++;
            if (rnd.nextInt(n) == 0) q = c;
        }
    }

    /** Satu kutipan acak, tanpa preferensi favorit/waktu. */
    static Quote pick(BufferedReader reader, int kind, int maxWeight, boolean arabOn, int last, Random rnd)
            throws IOException {
        Opts o = new Opts();
        o.kind = kind;
        o.maxWeight = maxWeight;
        o.arabOn = arabOn;
        o.last = last;
        return pick(reader, o, rnd);
    }

    /**
     * Satu kutipan acak sesuai jenis, bukan {@code last}, belum tampil pada putaran ini ({@code seen}), tidak
     * disembunyikan, temanya tidak dimatikan, dan sebisanya muat ({@code weight <= maxWeight}).
     * Urutan prioritas: "hanya favorit" -> favorit sering (40%) -> tema sesuai waktu/hari (60%) -> acak biasa.
     * Favorit tidak terikat {@code seen}. Pada mode campur, ayat dan hadis diundi seimbang (50:50).
     * Satu putaran baca. Bila tak ada yang muat, ukuran diabaikan. Bila semua kutipan layak sudah tampil, hasilnya null
     * dan {@code exhausted = true}. Null juga bila tak ada kutipan layak sama sekali.
     */
    static Quote pick(BufferedReader reader, Opts o, Random rnd) throws IOException {
        o.exhausted = false;
        Bucket[] b = {new Bucket(), new Bucket()}; // 0 = ayat, 1 = hadis
        Res favFit = new Res(), favLoose = new Res(), favAny = new Res(), prefFit = new Res();
        Quote eligibleAny = null;
        int eligibleNonLast = 0;
        int index = 0;
        String line;
        while ((line = reader.readLine()) != null) {
            Quote q = parse(line, index);
            if (q == null) continue;
            index++;
            if (!matches(q, o.kind) || o.blockedTags.contains(q.tag)) continue;
            String key = q.key();
            if (o.hidden.contains(key)) continue;
            boolean isLast = q.index == o.last;
            boolean fits = q.weight(o.arabOn) <= o.maxWeight;
            eligibleAny = q;
            if (!isLast) eligibleNonLast++;
            boolean fav = o.favMode != FAV_NORMAL && o.favs.contains(key);
            if (fav) {
                favAny.q = q;
                if (!isLast) {
                    favLoose.offer(q, rnd);
                    if (fits) favFit.offer(q, rnd);
                }
            }
            if (o.seen.contains(key)) continue;
            Bucket k = b[q.ayat ? 0 : 1];
            k.any = q;
            if (isLast) continue;
            k.nLoose++;
            if (rnd.nextInt(k.nLoose) == 0) k.loose = q;
            if (fits) {
                k.nFit++;
                if (rnd.nextInt(k.nFit) == 0) k.fit = q;
                if (preferred(q, o.prefer)) prefFit.offer(q, rnd);
            }
        }
        if (o.favMode == FAV_ONLY) {
            if (favFit.q != null) return favFit.q;
            if (favLoose.q != null) return favLoose.q;
            if (favAny.q != null) return favAny.q;
            // belum ada favorit: pakai pilihan biasa
        } else if (o.favMode == FAV_OFTEN && favFit.q != null && rnd.nextInt(100) < FAV_OFTEN_PCT) {
            return favFit.q;
        }
        if (b[0].loose == null && b[1].loose == null) {
            if (eligibleNonLast > 0) {
                o.exhausted = true; // semua yang layak sudah tampil: mulai putaran baru
                return null;
            }
            return eligibleAny; // hanya kutipan terakhir yang layak (atau tidak ada)
        }
        if (prefFit.q != null && rnd.nextInt(100) < PREFER_PCT) return prefFit.q;
        for (int tier = 0; tier < 3; tier++) {
            Quote a = tier == 0 ? b[0].fit : tier == 1 ? b[0].loose : b[0].any;
            Quote h = tier == 0 ? b[1].fit : tier == 1 ? b[1].loose : b[1].any;
            if (a != null && h != null) return rnd.nextBoolean() ? a : h;
            if (a != null) return a;
            if (h != null) return h;
        }
        return null;
    }

    /** Kutipan dengan nomor urut tertentu, atau null. */
    static Quote get(BufferedReader reader, int wanted) throws IOException {
        int index = 0;
        String line;
        while ((line = reader.readLine()) != null) {
            Quote q = parse(line, index);
            if (q == null) continue;
            if (index == wanted) return q;
            index++;
        }
        return null;
    }
}
