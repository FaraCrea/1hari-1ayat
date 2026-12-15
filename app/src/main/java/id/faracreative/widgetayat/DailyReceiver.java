package id.faracreative.widgetayat;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

/** Pengingat harian opsional: satu kutipan segar sebagai notifikasi pada jam pilihan. */
public class DailyReceiver extends BroadcastReceiver {
    private static final String CHANNEL = "harian";
    private static final int NOTIF_ID = 2;

    @Override
    public void onReceive(Context context, Intent intent) {
        try {
            if (Settings.dailyOn(context)) show(context);
        } finally {
            Scheduler.rearmDaily(context);
        }
    }

    private static void show(Context c) {
        if (Build.VERSION.SDK_INT >= 33
                && c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        Quotes.Quote q = QuoteManager.change(c);
        if (q == null) return;
        WidgetUpdater.refresh(c);
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        NotificationChannel ch = new NotificationChannel(CHANNEL, c.getString(R.string.daily_channel),
                NotificationManager.IMPORTANCE_LOW);
        ch.setShowBadge(false);
        nm.createNotificationChannel(ch);
        PendingIntent open = PendingIntent.getActivity(c, 3, new Intent(c, QuoteActivity.class),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        String body = q.text.length() > 600 ? q.text.substring(0, 600).trim() + "…" : q.text;
        Notification n = new Notification.Builder(c, CHANNEL)
                .setSmallIcon(R.drawable.ic_notif)
                .setContentTitle(q.header())
                .setContentText(q.text)
                .setStyle(new Notification.BigTextStyle().bigText(body + "\n\n" + q.source))
                .setContentIntent(open)
                .setAutoCancel(true)
                .build();
        nm.notify(NOTIF_ID, n);
    }
}
