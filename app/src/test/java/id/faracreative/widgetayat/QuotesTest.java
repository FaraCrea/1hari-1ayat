package id.faracreative.widgetayat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class QuotesTest {
    private static final String DATA = String.join("\n",
            "# komentar",
            "",
            "A|Sabar|ayat pendek|QS 1|arab1||latin1|dasar1",
            "H|Zikir Pagi dan Sore|hadis pendek|HR 1||penjelasan||",
            "A|Syukur|ayat yang jauh lebih panjang dari batas|QS 2|arab2|||",
            "H|Adab Tidur|hadis yang jauh lebih panjang dari batas|HR 2||||",
            "rusak|tanpa kolom cukup",
            "A|Doa|ayat lagi|QS 3|arab3|||");

    private static BufferedReader r(String s) {
        return new BufferedReader(new StringReader(s));
    }

    private static String all() throws IOException {
        return new String(Files.readAllBytes(Paths.get("src/main/res/raw/quotes.txt")), StandardCharsets.UTF_8);
    }

    private static Set<String> keys(String data, int... idx) throws IOException {
        Set<String> s = new HashSet<>();
        for (int i : idx) s.add(Quotes.get(r(data), i).key());
        return s;
    }

    @Test
    public void commentsBlankAndMalformedSkipped_indexStable() throws IOException {
        Quotes.Quote q = Quotes.get(r(DATA), 4);
        assertEquals("ayat lagi", q.text);
        assertEquals(4, q.index);
        assertEquals("arab3", q.arab);
        assertNull(Quotes.get(r(DATA), 5));
    }

    @Test
    public void optionalColumnsAndEscapes() {
        Quotes.Quote q = Quotes.parse("H|Tema|baris1\\nbaris2|HR X", 0);
        assertEquals("baris1\nbaris2", q.text);
        assertEquals("", q.arab);
        assertEquals("", q.expl);
        assertEquals("", q.latin);
        assertEquals("", q.basis);
        Quotes.Quote p = Quotes.parse("A|Tema|t|s|ar|keterangan\\npanjang|lat|dasar ini", 1);
        assertEquals("keterangan\npanjang", p.expl);
        assertEquals("lat", p.latin);
        assertEquals("dasar ini", p.basis);
    }

    @Test
    public void neverRepeatsLast() throws IOException {
        Random rnd = new Random(1);
        for (int last = 0; last < 5; last++) {
            for (int i = 0; i < 200; i++) {
                assertTrue(Quotes.pick(r(DATA), Quotes.KIND_MIX, 1000, false, last, rnd).index != last);
            }
        }
    }

    @Test
    public void kindFilter() throws IOException {
        Random rnd = new Random(2);
        Set<Integer> seen = new HashSet<>();
        for (int i = 0; i < 300; i++) {
            Quotes.Quote q = Quotes.pick(r(DATA), Quotes.KIND_AYAT, 1000, false, -1, rnd);
            assertTrue(q.ayat);
            seen.add(q.index);
            assertFalse(Quotes.pick(r(DATA), Quotes.KIND_HADIS, 1000, false, -1, rnd).ayat);
        }
        assertEquals(3, seen.size());
    }

    @Test
    public void respectsMaxWeightWhenPossible() throws IOException {
        Random rnd = new Random(4);
        for (int i = 0; i < 300; i++) {
            assertTrue(Quotes.pick(r(DATA), Quotes.KIND_MIX, 20, false, -1, rnd).text.length() <= 20);
        }
    }

    @Test
    public void arabicCountsTowardsWeight() throws IOException {
        Random rnd = new Random(9);
        for (int i = 0; i < 200; i++) {
            Quotes.Quote q = Quotes.pick(r(DATA), Quotes.KIND_MIX, 12, true, -1, rnd);
            assertEquals("hadis pendek", q.text);
        }
    }

    @Test
    public void fallsBackWhenNothingFits() throws IOException {
        assertNotNull(Quotes.pick(r(DATA), Quotes.KIND_MIX, 1, false, -1, new Random(5)));
    }

    @Test
    public void onlyOneCandidateIsReturnedEvenIfItIsLast() throws IOException {
        Quotes.Quote q = Quotes.pick(r("A|t|satu-satunya|QS"), Quotes.KIND_MIX, 100, false, 0, new Random(6));
        assertEquals(0, q.index);
    }

    @Test
    public void noMatchingKindGivesNull() throws IOException {
        assertNull(Quotes.pick(r("A|t|x|QS"), Quotes.KIND_HADIS, 100, false, -1, new Random(7)));
    }

    @Test
    public void mixIsBalancedBetweenKinds() throws IOException {
        StringBuilder sb = new StringBuilder("A|t|ayat tunggal|QS\n");
        for (int i = 0; i < 30; i++) sb.append("H|t|hadis ").append(i).append("|HR\n");
        Random rnd = new Random(10);
        int ayat = 0, n = 2000;
        for (int i = 0; i < n; i++) if (Quotes.pick(r(sb.toString()), Quotes.KIND_MIX, 100, false, -1, rnd).ayat) ayat++;
        assertTrue("ayat share " + ayat, ayat > n * 0.43 && ayat < n * 0.57);
    }

    // ---- favorit, waktu

    @Test
    public void favoritesOnlyMode() throws IOException {
        Quotes.Opts o = new Quotes.Opts();
        o.favMode = Quotes.FAV_ONLY;
        o.favs = keys(DATA, 3);
        Random rnd = new Random(11);
        for (int i = 0; i < 100; i++) assertEquals(3, Quotes.pick(r(DATA), o, rnd).index);
    }

    @Test
    public void favoritesOnlyModeWithNoFavoritesFallsBackToNormal() throws IOException {
        Quotes.Opts o = new Quotes.Opts();
        o.favMode = Quotes.FAV_ONLY;
        assertNotNull(Quotes.pick(r(DATA), o, new Random(12)));
    }

    @Test
    public void favoritesOftenBiasesButNotAlways() throws IOException {
        Quotes.Opts o = new Quotes.Opts();
        o.favMode = Quotes.FAV_OFTEN;
        o.favs = keys(DATA, 0);
        Random rnd = new Random(13);
        int hits = 0, n = 3000;
        for (int i = 0; i < n; i++) if (Quotes.pick(r(DATA), o, rnd).index == 0) hits++;
        assertTrue("hits " + hits, hits > n * 0.40 && hits < n * 0.65);
    }

    @Test
    public void timePreferenceBiasesTowardsMatchingTags() throws IOException {
        Quotes.Opts o = new Quotes.Opts();
        o.prefer = new String[]{"pagi"};
        Random rnd = new Random(14);
        int hits = 0, n = 3000;
        for (int i = 0; i < n; i++) if (Quotes.pick(r(DATA), o, rnd).tag.contains("Pagi")) hits++;
        assertTrue("hits " + hits, hits > n * 0.55);
    }

    @Test
    public void preferenceAlsoMatchesQuoteText() throws IOException {
        String d = "A|Tema A|isi biasa|QS\nH|Tema B|siapa berpuasa Ramadan diampuni|HR\nA|Tema C|isi lain|QS";
        Quotes.Opts o = new Quotes.Opts();
        o.prefer = new String[]{"ramadan"};
        Random rnd = new Random(20);
        int hits = 0, n = 2000;
        for (int i = 0; i < n; i++) if (Quotes.pick(r(d), o, rnd).index == 1) hits++;
        assertTrue("hits " + hits, hits > n * 0.55);
    }

    @Test
    public void lastIsNeverRepeatedEvenWithPreferences() throws IOException {
        Quotes.Opts o = new Quotes.Opts();
        o.prefer = new String[]{"pagi"};
        o.favMode = Quotes.FAV_OFTEN;
        o.favs = keys(DATA, 1);
        o.last = 1;
        Random rnd = new Random(15);
        for (int i = 0; i < 300; i++) assertTrue(Quotes.pick(r(DATA), o, rnd).index != 1);
    }

    // ---- sudah tampil, disembunyikan, tema dimatikan

    @Test
    public void seenQuotesAreSkippedUntilAllShown() throws IOException {
        Random rnd = new Random(30);
        Set<String> seen = new HashSet<>();
        Set<Integer> order = new HashSet<>();
        int last = -1;
        for (int i = 0; i < 5; i++) { // DATA punya 5 kutipan valid
            Quotes.Opts o = new Quotes.Opts();
            o.seen = seen;
            o.last = last;
            Quotes.Quote q = Quotes.pick(r(DATA), o, rnd);
            assertNotNull("putaran " + i, q);
            assertTrue("tidak boleh berulang dalam satu putaran", order.add(q.index));
            seen.add(q.key());
            last = q.index;
        }
        Quotes.Opts o = new Quotes.Opts();
        o.seen = seen;
        o.last = last;
        assertNull(Quotes.pick(r(DATA), o, rnd));
        assertTrue("harus memberi tanda habis", o.exhausted);
    }

    @Test
    public void hiddenQuotesNeverPicked() throws IOException {
        Quotes.Opts o = new Quotes.Opts();
        o.hidden = keys(DATA, 0, 1, 2);
        Random rnd = new Random(31);
        for (int i = 0; i < 300; i++) assertTrue(Quotes.pick(r(DATA), o, rnd).index >= 3);
    }

    @Test
    public void blockedTagsNeverPicked() throws IOException {
        Quotes.Opts o = new Quotes.Opts();
        o.blockedTags = new HashSet<>(Arrays.asList("Sabar", "Doa"));
        Random rnd = new Random(32);
        for (int i = 0; i < 300; i++) {
            String t = Quotes.pick(r(DATA), o, rnd).tag;
            assertFalse(t.equals("Sabar") || t.equals("Doa"));
        }
    }

    @Test
    public void everythingBlockedGivesNullNotExhausted() throws IOException {
        Quotes.Opts o = new Quotes.Opts();
        o.blockedTags = new HashSet<>(Arrays.asList("A"));
        assertNull(Quotes.pick(r("A|A|x|QS"), o, new Random(33)));
        assertFalse(o.exhausted);
    }

    @Test
    public void favoritesIgnoreSeen() throws IOException {
        Quotes.Opts o = new Quotes.Opts();
        o.favMode = Quotes.FAV_ONLY;
        o.favs = keys(DATA, 2);
        o.seen = keys(DATA, 2);
        assertEquals(2, Quotes.pick(r(DATA), o, new Random(34)).index);
    }

    @Test
    public void keyIsStableAndDistinct() throws IOException {
        Quotes.Quote a = Quotes.get(r(DATA), 0), b = Quotes.get(r(DATA), 1);
        assertEquals(a.key(), Quotes.get(r(DATA), 0).key());
        assertFalse(a.key().equals(b.key()));
    }

    @Test
    public void textIsKeptVerbatimAndShareIncludesArabic() {
        Quotes.Quote q = Quotes.parse("H|T|Dia berkata, \"Salat itu cahaya\" ﷺ.|HR. Muslim no. 223|عربي|", 0);
        assertEquals("Dia berkata, \"Salat itu cahaya\" ﷺ.", q.text);
        assertEquals("عربي\n\nDia berkata, \"Salat itu cahaya\" ﷺ.\n\n— HR. Muslim no. 223", q.shareText());
    }

    // ---- Berkas data asli

    @Test
    public void realFileIsWellFormedAndVerified() throws IOException {
        BufferedReader br = r(all());
        String line;
        int a = 0, h = 0, idx = 0, explH = 0, withLatin = 0;
        Set<String> keys = new HashSet<>();
        while ((line = br.readLine()) != null) {
            if (line.isEmpty() || line.charAt(0) == '#') continue;
            assertEquals("9 kolom: " + line, 9, line.split("\\|", -1).length);
            Quotes.Quote q = Quotes.parse(line, idx++);
            assertNotNull(line, q);
            assertFalse(line, q.text.isEmpty());
            assertFalse(line, q.tag.isEmpty());
            assertTrue(line, q.source.startsWith(q.ayat ? "QS. " : "HR. "));
            assertFalse("potongan", q.source.toLowerCase().contains("potongan"));
            assertFalse(q.arab.isEmpty());
            assertFalse("dasar wajib ada: " + q.source, q.basis.isEmpty());
            assertFalse("renungan wajib ada: " + q.source, q.renungan.isEmpty());
            assertTrue("renungan berakhir doa/harapan: " + q.source, q.renungan.length() > 60);
            assertTrue("duplikat " + q.source, keys.add(q.key()));
            if (q.ayat) {
                a++;
                assertFalse("Latin ayat wajib: " + q.source, q.latin.isEmpty());
                withLatin++;
            } else {
                h++;
                if (!q.expl.isEmpty()) explH++;
                // Hadis: wajib bernomor, berderajat Sahih, dan terverifikasi ke korpus
                assertTrue("nomor rujukan: " + q.source, q.source.matches(".*no\\. \\d+.*"));
                assertTrue("derajat: " + q.source, q.source.contains("Sahih") || q.source.contains("Muttafaq"));
                assertTrue("dasar: " + q.basis, q.basis.startsWith("Dasar: teks Arab hadis ini cocok dengan "));
                assertFalse("hadis lemah tidak boleh ada: " + q.source, q.source.toLowerCase().contains("hasan")
                        || q.source.toLowerCase().contains("daif"));
                if (!q.source.contains("Bukhari") && !q.source.contains("Muslim")) {
                    assertTrue("Sunan harus Sahih menurut Al-Albani: " + q.source, q.source.contains("Al-Albani"));
                }
            }
        }
        assertTrue("ayat " + a, a >= 380);
        assertTrue("hadis " + h, h >= 250);
        assertTrue("penjelasan hadis hampir semua: " + explH + "/" + h, explH > h * 0.9);
        assertEquals(a, withLatin);
    }

    @Test
    public void realFileCoversEveryQuoteWithNoRepeatInARound() throws IOException {
        String all = all();
        int total = 0;
        BufferedReader br = r(all);
        String line;
        while ((line = br.readLine()) != null) if (Quotes.parse(line, 0) != null) total++;
        Random rnd = new Random(8);
        int last = -1, rounds = 0;
        Set<String> seen = new HashSet<>();
        Set<Integer> everSeen = new HashSet<>();
        for (int i = 0; i < total * 3; i++) {
            Quotes.Opts o = new Quotes.Opts();
            o.seen = seen;
            o.last = last;
            Quotes.Quote q = Quotes.pick(r(all), o, rnd);
            if (q == null) {
                assertTrue(o.exhausted);
                rounds++;
                seen.clear();
                o.seen = seen;
                q = Quotes.pick(r(all), o, rnd);
            }
            assertTrue("tidak boleh berulang dalam satu putaran", seen.add(q.key()));
            assertTrue(q.index != last);
            last = q.index;
            everSeen.add(q.index);
        }
        assertTrue("minimal dua putaran penuh", rounds >= 2);
        assertEquals(total, everSeen.size());
    }

    @Test
    public void realFileEveryTimeSlotAndOccasionHasEnoughQuotes() throws IOException {
        String[][] sets = {TimeRules.PAGI, TimeRules.SIANG, TimeRules.SORE, TimeRules.MALAM};
        for (String[] pref : sets) assertTrue(Arrays.toString(pref), matching(pref) >= 60);
        assertTrue("Jumat", matching(Occasions.JUMAT) >= 5);
        assertTrue("Ramadan", matching(Occasions.RAMADAN) >= 8);
        assertTrue("Senin-Kamis", matching(Occasions.SENIN_KAMIS) >= 8);
    }

    private static int matching(String[] pref) throws IOException {
        BufferedReader br = r(all());
        String line;
        int n = 0, idx = 0;
        Quotes.Opts o = new Quotes.Opts();
        o.prefer = pref;
        while ((line = br.readLine()) != null) {
            Quotes.Quote q = Quotes.parse(line, idx);
            if (q == null) continue;
            idx++;
            String t = (q.tag + " " + q.text).toLowerCase();
            for (String k : pref) if (t.contains(k)) { n++; break; }
        }
        return n;
    }
}
