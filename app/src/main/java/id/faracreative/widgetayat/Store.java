package id.faracreative.widgetayat;

import android.content.Context;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

/** Data kutipan dimuat sekali lalu disimpan di memori (versi 3.x membaca ulang 1,1 MB setiap kali ganti). */
public final class Store {
    private static volatile List<Quotes.Quote> all;
    private static volatile HashMap<String, Quotes.Quote> byKey;
    private static volatile String raw = "";
    private static final Random RANDOM = new Random();

    private Store() {}

    public static List<Quotes.Quote> all(Context c) {
        List<Quotes.Quote> a = all;
        if (a != null) return a;
        synchronized (Store.class) {
            if (all == null) {
                try (InputStream in = c.getApplicationContext().getResources().openRawResource(R.raw.quotes)) {
                    ByteArrayOutputStream out = new ByteArrayOutputStream(1 << 20);
                    byte[] b = new byte[65536];
                    int n;
                    while ((n = in.read(b)) > 0) out.write(b, 0, n);
                    raw = new String(out.toByteArray(), StandardCharsets.UTF_8);
                    List<Quotes.Quote> list = QuoteData.parseAll(new BufferedReader(new StringReader(raw)));
                    HashMap<String, Quotes.Quote> m = new HashMap<>();
                    for (Quotes.Quote q : list) m.put(q.key(), q);
                    byKey = m;
                    all = list;
                } catch (Exception e) {
                    all = Collections.emptyList();
                    byKey = new HashMap<>();
                }
            }
            return all;
        }
    }

    /**
     * Satu pilihan dengan aturan yang sama persis seperti 3.x (Quotes.pick, diuji di src/test), hanya saja dari
     * salinan di memori, bukan membaca ulang berkas.
     */
    static Quotes.Quote pickOnce(Context c, Quotes.Opts o) {
        all(c);
        try (BufferedReader r = new BufferedReader(new StringReader(raw))) {
            return Quotes.pick(r, o, RANDOM);
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    public static Quotes.Quote get(Context c, int index) {
        List<Quotes.Quote> a = all(c);
        return index >= 0 && index < a.size() ? a.get(index) : null;
    }

    public static Quotes.Quote byKey(Context c, String key) {
        all(c);
        return byKey.get(key);
    }
}
