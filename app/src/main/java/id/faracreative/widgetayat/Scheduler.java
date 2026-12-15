package id.faracreative.widgetayat;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;

import java.util.Calendar;

/**
 * Menyelaraskan service layar dan alarm dengan pengaturan.
 * Alarm tidak membangunkan HP (ELAPSED_REALTIME, tidak eksak): mode jam/harian cukup berganti saat HP sudah aktif.
 * Pada mode layar, alarm hanya cadangan bila service dimatikan sistem. Pengingat harian memakai satu alarm tidak eksak.
 */
final class Scheduler {
    private Scheduler() {
    }

    static void apply(Context ctx) {
        Context c = ctx.getApplicationContext();
        applyAlarm(c);
        applyService(c);
        applyDaily(c);
    }

    private static PendingIntent alarmIntent(Context c) {
        return PendingIntent.getBroadcast(c, 0, new Intent(c, AlarmReceiver.class),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    private static void applyAlarm(Context c) {
        AlarmManager am = c.getSystemService(AlarmManager.class);
        PendingIntent pi = alarmIntent(c);
        am.cancel(pi);
        if (!WidgetUpdater.hasWidgets(c)) return; // tanpa widget tidak ada yang perlu diperbarui
        long interval;
        switch (Settings.trigger(c)) {
            case Trigger.HOURS:
                interval = Settings.hours(c) * AlarmManager.INTERVAL_HOUR;
                break;
            case Trigger.DAILY:
                interval = AlarmManager.INTERVAL_HOUR;
                break;
            default:
                interval = 3 * AlarmManager.INTERVAL_HOUR;
        }
        am.setInexactRepeating(AlarmManager.ELAPSED_REALTIME, SystemClock.elapsedRealtime() + interval, interval, pi);
    }

    private static void applyService(Context c) {
        Intent svc = new Intent(c, ScreenService.class);
        boolean want = Settings.needsService(c) && Settings.serviceOn(c) && WidgetUpdater.hasWidgets(c);
        if (want) {
            try {
                c.startForegroundService(svc);
            } catch (RuntimeException e) {
                // Android 12+ menolak start dari latar belakang; akan dicoba lagi saat app dibuka / boot.
            }
        } else {
            c.stopService(svc);
        }
    }

    private static PendingIntent dailyIntent(Context c) {
        return PendingIntent.getBroadcast(c, 1, new Intent(c, DailyReceiver.class),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    /** Waktu (ms) kemunculan berikutnya pukul {@code hour}:00, minimal semenit dari {@code now}. */
    static long nextDaily(long now, int hour) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(now);
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        if (cal.getTimeInMillis() <= now + 60_000L) cal.add(Calendar.DAY_OF_YEAR, 1);
        return cal.getTimeInMillis();
    }

    private static void applyDaily(Context c) {
        AlarmManager am = c.getSystemService(AlarmManager.class);
        PendingIntent pi = dailyIntent(c);
        am.cancel(pi);
        if (!Settings.dailyOn(c)) return;
        am.setAndAllowWhileIdle(AlarmManager.RTC, nextDaily(System.currentTimeMillis(), Settings.dailyHour(c)), pi);
    }

    /** Dipanggil DailyReceiver setelah notifikasi: pasang alarm untuk besok. */
    static void rearmDaily(Context ctx) {
        applyDaily(ctx.getApplicationContext());
    }
}
