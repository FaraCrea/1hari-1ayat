package id.faracreative.widgetayat;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Daftar kutipan di memori untuk Pustaka: urai semua (memakai Quotes.parse), hitung tema, dan cari.
 * Kelas ini tidak bergantung pada Android agar bisa diuji di JVM biasa.
 */
public final class QuoteData {
    private QuoteData() {}

    public static List<Quotes.Quote> parseAll(BufferedReader r) throws IOException {
        ArrayList<Quotes.Quote> out = new ArrayList<>(700);
        String line;
        while ((line = r.readLine()) != null) {
            Quotes.Quote q = Quotes.parse(line, out.size());
            if (q != null) out.add(q);
        }
        out.trimToSize();
        return Collections.unmodifiableList(out);
    }

    /** Jumlah kutipan per tema, urut dari yang terbanyak. kind: 0 semua, 1 ayat, 2 hadis. */
    public static LinkedHashMap<String, Integer> tagCounts(List<Quotes.Quote> all, int kind) {
        LinkedHashMap<String, Integer> m = new LinkedHashMap<>();
        for (Quotes.Quote q : all) {
            if (kind == 1 && !q.ayat) continue;
            if (kind == 2 && q.ayat) continue;
            Integer n = m.get(q.tag);
            m.put(q.tag, n == null ? 1 : n + 1);
        }
        ArrayList<Map.Entry<String, Integer>> list = new ArrayList<>(m.entrySet());
        Collections.sort(list, (a, b) -> {
            int c = b.getValue() - a.getValue();
            return c != 0 ? c : a.getKey().compareTo(b.getKey());
        });
        LinkedHashMap<String, Integer> sorted = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> e : list) sorted.put(e.getKey(), e.getValue());
        return sorted;
    }

    /**
     * Pencarian sederhana: semua kata harus ada (di tema, terjemah, sumber, atau renungan).
     * kind: 0 semua, 1 ayat, 2 hadis. tag: null untuk semua tema.
     */
    public static List<Quotes.Quote> search(List<Quotes.Quote> all, String query, int kind, String tag) {
        String[] words = query == null ? new String[0] : query.trim().toLowerCase(Locale.ROOT).split("\\s+");
        ArrayList<Quotes.Quote> out = new ArrayList<>();
        for (Quotes.Quote q : all) {
            if (kind == 1 && !q.ayat) continue;
            if (kind == 2 && q.ayat) continue;
            if (tag != null && !tag.equals(q.tag)) continue;
            boolean ok = true;
            for (String w : words) {
                if (w.isEmpty()) continue;
                if (!q.lower().contains(w)) { ok = false; break; }
            }
            if (ok) out.add(q);
        }
        return out;
    }
}
