package id.faracreative.widgetayat;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;

/** Layanan kecil yang hanya mendengarkan layar menyala/HP dibuka. Tanpa polling. */
public class ScreenService extends Service {
    private BroadcastReceiver receiver;

    private final BroadcastReceiver onScreen = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) {
            PendingWork.run(this, () -> Engine.maybeChange(c, Engine.REASON_SCREEN));
        }
    };

    @Override public IBinder onBind(Intent i) { return null; }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        NotificationChannel ch = new NotificationChannel("layanan", getString(R.string.notif_channel), NotificationManager.IMPORTANCE_MIN);
        ch.setShowBadge(false);
        ch.setSound(null, null);
        ch.enableVibration(false);
        nm.createNotificationChannel(ch);
        Notification n = new Notification.Builder(this, "layanan")
                .setSmallIcon(R.drawable.ic_notif)
                .setContentText(getString(R.string.notif_text))
                .setColor(0xFF1F6B52)
                .setContentIntent(PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class),
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE))
                .setOngoing(true).setShowWhen(false).build();
        if (Build.VERSION.SDK_INT >= 34) startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        else startForeground(1, n);
        unregister();
        String action = Prefs.trigger(this) == Prefs.TRIGGER_UNLOCK ? Intent.ACTION_USER_PRESENT : Intent.ACTION_SCREEN_ON;
        registerReceiver(onScreen, new IntentFilter(action));
        receiver = onScreen;
        return START_STICKY;
    }

    private void unregister() {
        if (receiver != null) {
            try { unregisterReceiver(receiver); } catch (IllegalArgumentException ignored) {}
            receiver = null;
        }
    }

    @Override
    public void onDestroy() {
        unregister();
        super.onDestroy();
    }
}
