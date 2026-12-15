package id.faracreative.widgetayat;

import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.os.Bundle;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/** Memilih dan mengingat kutipan yang sedang tampil. Semua dari res/raw/quotes.txt, offline. */
final class QuoteManager {
    private QuoteManager() {
    }

    static BufferedReader open(Context c) {
        return new BufferedReader(new InputStreamReader(
                c.getResources().openRawResource(R.raw.quotes), StandardCharsets.UTF_8));
    }

    static int today() {
        Calendar cal = Calendar.getInstance();
        return cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR);
    }

    /** Kutipan yang sedang tampil; bila belum ada, pilih satu. */
    static Quotes.Quote current(Context c) {
        Quotes.Quote q = get(c, Settings.lastIndex(c));
        return q != null ? q : change(c);
    }

    /** Kutipan dengan nomor urut tertentu, atau null. */
    static Quotes.Quote get(Context c, int idx) {
        if (idx < 0) return null;
        try (BufferedReader r = open(c)) {
            return Quotes.get(r, idx);
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    /** Ukuran widget (dp) menurut posisi potret: lebar minimum, tinggi maksimum. */
    static int[] sizeDp(AppWidgetManager m, int id) {
        Bundle o = m.getAppWidgetOptions(id);
        int w = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250);
        int h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        if (h <= 0) h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 180);
        return new int[]{w, h};
    }

    /** Opsi pemilihan menurut semua pengaturan dan ukuran widget terkecil. */
    static Quotes.Opts options(Context c) {
        Quotes.Opts o = new Quotes.Opts();
        o.kind = Settings.kind(c);
        o.last = Settings.lastIndex(c);
        o.favs = Settings.favs(c);
        o.favMode = Settings.favMode(c);
        o.hidden = Settings.hidden(c);
        o.blockedTags = Settings.blockedTags(c);
        o.seen = Settings.seen(c);
        if (Settings.timeAware(c)) {
            o.prefer = TimeRules.preferred(Calendar.getInstance().get(Calendar.HOUR_OF_DAY), LocalDate.now());
        }
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, QuoteWidgetProvider.class));
        int best = Integer.MAX_VALUE;
        boolean arab = false;
        for (int id : ids) {
            Appearance a = Appearance.load(c, id);
            int[] s = sizeDp(m, id);
            best = Math.min(best, Fit.capacity(s[0], s[1], a.showTag ? WidgetUpdater.TAG_SP : 0,
                    a.showSrc ? WidgetUpdater.SRC_SP : 0, a.sizeSp));
            arab |= a.arab;
        }
        o.maxWeight = best;
        o.arabOn = arab;
        return o;
    }

    /** Ganti ke kutipan baru: tidak sama dengan yang terakhir, belum tampil pada putaran ini. */
    static Quotes.Quote change(Context c) {
        Quotes.Opts o = options(c);
        Quotes.Quote q = pickOnce(c, o);
        if (q == null && o.exhausted) {
            Settings.clearSeen(c);
            o.seen = Collections.emptySet();
            q = pickOnce(c, o);
        }
        if (q == null && !o.exhausted && !o.blockedTags.isEmpty()) {
            o.blockedTags = Collections.emptySet(); // semua tema dimatikan: abaikan filter tema daripada kosong
            q = pickOnce(c, o);
        }
        if (q != null) {
            Settings.addSeen(c, q.key());
            Settings.remember(c, q.index, System.currentTimeMillis(), today());
        }
        return q;
    }

    private static Quotes.Quote pickOnce(Context c, Quotes.Opts o) {
        try (BufferedReader r = open(c)) {
            return Quotes.pick(r, o, new Random());
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    /** Ganti hanya bila aturan pemicu mengizinkan. True bila kutipan berganti. */
    static boolean maybeChange(Context c, int source) {
        boolean due = Trigger.shouldChange(Settings.trigger(c), Settings.hours(c), Settings.lastMs(c),
                System.currentTimeMillis(), Settings.lastDay(c), today(), source, Settings.quietNow(c));
        if (!due) return false;
        return change(c) != null;
    }

    /** Semua kutipan yang kuncinya ada di {@code keys}, urut seperti di berkas. */
    static List<Quotes.Quote> byKeys(Context c, Set<String> keys) {
        List<Quotes.Quote> out = new ArrayList<>();
        if (keys.isEmpty()) return out;
        try (BufferedReader r = open(c)) {
            String line;
            int index = 0;
            while ((line = r.readLine()) != null) {
                Quotes.Quote q = Quotes.parse(line, index);
                if (q == null) continue;
                index++;
                if (keys.contains(q.key())) out.add(q);
            }
        } catch (IOException | RuntimeException ignored) {
        }
        return out;
    }

    /** Semua tema beserta jumlah ayat dan hadisnya: tag -> {ayat, hadis}. */
    static Map<String, int[]> tagCounts(Context c) {
        Map<String, int[]> out = new LinkedHashMap<>();
        try (BufferedReader r = open(c)) {
            String line;
            int index = 0;
            while ((line = r.readLine()) != null) {
                Quotes.Quote q = Quotes.parse(line, index);
                if (q == null) continue;
                index++;
                int[] n = out.get(q.tag);
                if (n == null) {
                    n = new int[2];
                    out.put(q.tag, n);
                }
                n[q.ayat ? 0 : 1]++;
            }
        } catch (IOException | RuntimeException ignored) {
        }
        return out;
    }
}
