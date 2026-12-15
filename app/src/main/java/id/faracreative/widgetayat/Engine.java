package id.faracreative.widgetayat;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.SystemClock;

import java.time.LocalDate;
import java.util.Calendar;
import java.util.Collections;

/** Otak aplikasi: memilih kutipan, menentukan kapan berganti, dan menjadwalkan alarm/layanan. */
public final class Engine {
    public static final int REASON_SCREEN = Trigger.SRC_EVENT, REASON_ALARM = Trigger.SRC_ALARM;
    private static final int PI_FLAGS = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;

    private Engine() {}

    public static Quotes.Quote currentOrNull(Context c) {
        return Store.get(c, Prefs.i(c, "last_index", -1));
    }

    /** Kutipan aktif; bila belum ada, pilih satu. */
    public static Quotes.Quote current(Context c) {
        Quotes.Quote q = currentOrNull(c);
        return q != null ? q : change(c);
    }

    /** Kata kunci yang diutamakan sekarang (hari khusus atau waktu), atau null. */
    public static String[] preferNow(Context c) {
        if (!Prefs.timeAware(c)) return null;
        return TimeRules.preferred(Calendar.getInstance().get(Calendar.HOUR_OF_DAY), LocalDate.now(), Prefs.hijriOffset(c));
    }

    /** Opsi pemilihan menurut semua pengaturan dan ukuran widget terkecil (sama seperti 3.x). */
    public static Quotes.Opts opts(Context c) {
        Quotes.Opts o = new Quotes.Opts();
        o.kind = Prefs.kind(c);
        o.last = Prefs.i(c, "last_index", -1);
        o.favs = Prefs.set(c, "favs");
        o.favMode = Prefs.favMode(c);
        o.hidden = Prefs.set(c, "hidden");
        o.blockedTags = Prefs.set(c, "blocked_tags");
        o.seen = Prefs.seen(c);
        o.prefer = preferNow(c);
        int[] lim = Widgets.limits(c);
        o.maxWeight = lim[0];
        o.arabOn = lim[1] == 1;
        return o;
    }

    /** Pilih tanpa mengubah widget: putaran baru bila habis, abaikan filter tema bila semua tema dimatikan. */
    static Quotes.Quote pick(Context c, Quotes.Opts o, boolean resetSeen) {
        Quotes.Quote q = Store.pickOnce(c, o);
        if (q == null && o.exhausted) {
            if (resetSeen) Prefs.put(c, "seen", "");
            o.seen = Collections.emptySet();
            q = Store.pickOnce(c, o);
        }
        if (q == null && !o.exhausted && !o.blockedTags.isEmpty()) {
            o.blockedTags = Collections.emptySet();
            q = Store.pickOnce(c, o);
        }
        return q;
    }

    /** Ganti ke kutipan baru dan gambar ulang widget. */
    public static synchronized Quotes.Quote change(Context c) {
        if (Store.all(c).isEmpty()) return null;
        Quotes.Quote q = pick(c, opts(c), true);
        if (q != null) show(c, q, true);
        return q;
    }

    /** Tampilkan kutipan tertentu (dari Pustaka, Favorit, atau Riwayat) di widget. */
    public static void show(Context c, Quotes.Quote q, boolean markSeen) {
        if (markSeen) Prefs.addSeen(c, q.key());
        Calendar cal = Calendar.getInstance();
        Prefs.p(c).edit().putInt("last_index", q.index).putLong("last_ms", System.currentTimeMillis())
                .putInt("last_day", Prefs.dayIndex(cal)).apply();
        Prefs.pushHistory(c, q.key());
        Prefs.put(c, "shown_total", Prefs.i(c, "shown_total", 0) + 1);
        Widgets.updateAll(c);
    }

    /** Dipanggil oleh layanan layar dan alarm; mengganti hanya bila aturan pemicu (Trigger, diuji) terpenuhi. */
    public static boolean maybeChange(Context c, int source) {
        boolean due = Trigger.shouldChange(Prefs.trigger(c), Prefs.hours(c), Prefs.l(c, "last_ms", 0),
                System.currentTimeMillis(), Prefs.i(c, "last_day", 0), Prefs.dayIndex(Calendar.getInstance()),
                source, quietNow(c));
        return due && change(c) != null;
    }

    /** True bila sekarang di dalam jam tidur (mode tenang). */
    public static boolean quietNow(Context c) {
        return TimeRules.isQuiet(Prefs.b(c, "quiet_on", false), Prefs.i(c, "quiet_start", 22),
                Prefs.i(c, "quiet_end", 4), Calendar.getInstance().get(Calendar.HOUR_OF_DAY));
    }

    /** Pasang ulang alarm pergantian dan layanan layar sesuai pengaturan. */
    public static void apply(Context c) {
        Context app = c.getApplicationContext();
        AlarmManager am = (AlarmManager) app.getSystemService(Context.ALARM_SERVICE);
        PendingIntent pi = PendingIntent.getBroadcast(app, 0, new Intent(app, AlarmReceiver.class), PI_FLAGS);
        am.cancel(pi);
        boolean widgets = Widgets.any(app);
        int trig = Prefs.trigger(app);
        if (widgets) {
            long every = trig == Prefs.TRIGGER_HOURS ? Prefs.hours(app) * 3600_000L
                    : trig == Prefs.TRIGGER_DAILY ? 3600_000L : 3 * 3600_000L;
            am.setInexactRepeating(AlarmManager.ELAPSED_REALTIME, SystemClock.elapsedRealtime() + every, every, pi);
        }
        Intent svc = new Intent(app, ScreenService.class);
        boolean screen = (trig == Prefs.TRIGGER_SCREEN || trig == Prefs.TRIGGER_UNLOCK) && Prefs.serviceOn(app) && widgets;
        try {
            if (screen) app.startForegroundService(svc);
            else app.stopService(svc);
        } catch (RuntimeException e) {
            // Android 12+ bisa menolak memulai layanan dari latar; alarm 3 jam tetap jadi cadangan.
        }
        applyDaily(app);
    }

    /** Pengingat harian: satu kutipan sebagai notifikasi pada jam pilihan. */
    public static void applyDaily(Context c) {
        Context app = c.getApplicationContext();
        AlarmManager am = (AlarmManager) app.getSystemService(Context.ALARM_SERVICE);
        PendingIntent pi = PendingIntent.getBroadcast(app, 1, new Intent(app, DailyReceiver.class), PI_FLAGS);
        am.cancel(pi);
        if (!Prefs.b(app, "daily_on", false)) return;
        Calendar t = Calendar.getInstance();
        t.set(Calendar.HOUR_OF_DAY, Prefs.i(app, "daily_hour", 6));
        t.set(Calendar.MINUTE, 0);
        t.set(Calendar.SECOND, 0);
        t.set(Calendar.MILLISECOND, 0);
        if (t.getTimeInMillis() <= System.currentTimeMillis() + 5000) t.add(Calendar.DAY_OF_YEAR, 1);
        long at = t.getTimeInMillis();
        if (Build.VERSION.SDK_INT >= 31 && am.canScheduleExactAlarms()) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
        } else {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
        }
    }
}
