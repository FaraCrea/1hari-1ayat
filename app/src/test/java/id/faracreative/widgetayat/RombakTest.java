package id.faracreative.widgetayat;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/** Uji tambahan versi 4: data tidak berubah, Pustaka, pencarian, dan hari khusus dengan koreksi Hijriah. */
public class RombakTest {
    private static final String DATA = "src/main/res/raw/quotes.txt";

    private static List<Quotes.Quote> all() throws Exception {
        try (BufferedReader r = Files.newBufferedReader(Paths.get(DATA), StandardCharsets.UTF_8)) {
            return QuoteData.parseAll(r);
        }
    }

    @Test
    public void dataSamaPersisDenganVersi33() throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        try (InputStream in = Files.newInputStream(Paths.get(DATA))) {
            byte[] b = new byte[65536];
            int n;
            while ((n = in.read(b)) > 0) md.update(b, 0, n);
        }
        StringBuilder sb = new StringBuilder();
        for (byte x : md.digest()) sb.append(String.format("%02x", x));
        assertEquals("c0e19dcbfa8b5f5c87aa0c32f3c732454d6ff7362d8a475c4b475ee6d662dc9a", sb.toString());
    }

    @Test
    public void semuaKutipanPunyaSumber() throws Exception {
        List<Quotes.Quote> a = all();
        assertEquals(681, a.size());
        int ayat = 0;
        for (Quotes.Quote q : a) {
            assertFalse("tanpa sumber: " + q.text, q.source.trim().isEmpty());
            if (q.ayat) {
                ayat++;
                assertTrue(q.source, q.source.startsWith("QS."));
            }
        }
        assertEquals(402, ayat);
    }

    @Test
    public void nomorUrutSamaDenganQuotesGet() throws Exception {
        List<Quotes.Quote> a = all();
        for (int i : new int[]{0, 1, 200, 401, 402, 680}) {
            try (BufferedReader r = Files.newBufferedReader(Paths.get(DATA), StandardCharsets.UTF_8)) {
                Quotes.Quote g = Quotes.get(r, i);
                assertEquals(g.key(), a.get(i).key());
                assertEquals(i, a.get(i).index);
            }
        }
    }

    @Test
    public void hitungTema() throws Exception {
        Map<String, Integer> ayat = QuoteData.tagCounts(all(), Quotes.KIND_AYAT);
        Map<String, Integer> hadis = QuoteData.tagCounts(all(), Quotes.KIND_HADIS);
        int na = 0, nh = 0;
        for (int v : ayat.values()) na += v;
        for (int v : hadis.values()) nh += v;
        assertEquals(402, na);
        assertEquals(279, nh);
    }

    @Test
    public void pencarian() throws Exception {
        List<Quotes.Quote> a = all();
        assertFalse(QuoteData.search(a, "al-fatihah", Quotes.KIND_MIX, null).isEmpty());
        for (Quotes.Quote q : QuoteData.search(a, "sabar", Quotes.KIND_HADIS, null)) assertFalse(q.ayat);
        assertEquals(a.size(), QuoteData.search(a, "  ", Quotes.KIND_MIX, null).size());
        assertTrue(QuoteData.search(a, "zzqqxx", Quotes.KIND_MIX, null).isEmpty());
    }

    @Test
    public void teksBagikan() throws Exception {
        Quotes.Quote q = all().get(0);
        assertEquals(q.shareText(), q.shareText(true, false));
        assertTrue(q.shareText(false, false).startsWith(q.text));
    }

    @Test
    public void koreksiHijriah() {
        LocalDate d = LocalDate.of(2026, 3, 6); // Jumat
        for (int i = 0; i < 400; i++) {
            LocalDate x = d.plusDays(i);
            assertArrayEquals(Occasions.keywords(x), Occasions.keywords(x, 0));
        }
        // 1 Ramadan 1447 H (Umm al-Qura) = 18 Feb 2026; sehari sebelumnya bergeser +1 menjadi Ramadan.
        assertArrayEquals(Occasions.RAMADAN, Occasions.keywords(LocalDate.of(2026, 2, 18), 0));
        assertArrayEquals(Occasions.RAMADAN, Occasions.keywords(LocalDate.of(2026, 2, 17), 1));
        assertEquals("Ramadan", Occasions.name(LocalDate.of(2026, 2, 20), 0));
        assertEquals("Jumat", Occasions.name(LocalDate.of(2026, 12, 18), 0));
        assertTrue(Occasions.hijriText(LocalDate.of(2026, 2, 18), 0).startsWith("1 Ramadan 1447"));
        assertEquals("pagi", Occasions.partOfDay(6));
        assertEquals("malam", Occasions.partOfDay(23));
    }
}
