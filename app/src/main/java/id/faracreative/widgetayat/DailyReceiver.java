package id.faracreative.widgetayat;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;


/** Pengingat harian: kirim satu kutipan sebagai notifikasi, lalu jadwalkan besok. */
public class DailyReceiver extends BroadcastReceiver {
    static final int NOTIF_ID = 7;

    @Override
    public void onReceive(Context c, Intent i) {
        PendingWork.run(this, () -> {
            // Sama seperti 3.x: pengingat mengganti kutipan widget lalu menampilkannya sebagai notifikasi.
            try { if (Prefs.b(c, "daily_on", false)) post(c, Engine.change(c)); } finally { Engine.applyDaily(c); }
        });
    }

    static void post(Context c, Quotes.Quote q) {
        if (q == null) return;
        if (android.os.Build.VERSION.SDK_INT >= 33 && c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) return;
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        NotificationChannel ch = new NotificationChannel("harian", c.getString(R.string.daily_channel), NotificationManager.IMPORTANCE_LOW);
        ch.setShowBadge(false);
        nm.createNotificationChannel(ch);
        String body = q.text.length() > 600 ? q.text.substring(0, 600) + "…" : q.text;
        body = body + "\n— " + q.source;
        int f = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        Intent open = new Intent(c, QuoteActivity.class).putExtra("index", q.index)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent piOpen = PendingIntent.getActivity(c, 100, open, f);
        PendingIntent piFav = PendingIntent.getBroadcast(c, 101,
                new Intent(c, ActionReceiver.class).setAction(ActionReceiver.FAV).putExtra("index", q.index), f);
        Notification n = new Notification.Builder(c, "harian")
                .setSmallIcon(R.drawable.ic_notif)
                .setColor(0xFF1F6B52)
                .setContentTitle(q.header())
                .setContentText(q.text)
                .setStyle(new Notification.BigTextStyle().bigText(body))
                .setContentIntent(piOpen)
                .addAction(new Notification.Action.Builder(null, "♡ Favorit", piFav).build())
                .addAction(new Notification.Action.Builder(null, "Bagikan", PendingIntent.getActivity(c, 102,
                        new Intent(c, ShareActivity.class).putExtra("index", q.index).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), f)).build())
                .setAutoCancel(true)
                .build();
        try { nm.notify(NOTIF_ID, n); } catch (SecurityException ignored) {}
    }
}
