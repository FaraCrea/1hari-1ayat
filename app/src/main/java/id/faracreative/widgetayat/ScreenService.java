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

/**
 * Service sangat ringan: hanya memegang satu receiver dinamis (ACTION_SCREEN_ON atau ACTION_USER_PRESENT, sesuai
 * pengaturan). Tidak ada thread, timer, atau polling. Receiver dinamis wajib karena Android 8+ melarang keduanya
 * didaftarkan lewat manifest.
 */
public class ScreenService extends Service {
    private static final String CHANNEL = "layanan";
    private static final int NOTIF_ID = 1;

    private BroadcastReceiver receiver;

    private final BroadcastReceiver onScreen = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (QuoteManager.maybeChange(context, Trigger.SRC_EVENT)) WidgetUpdater.refresh(context);
        }
    };

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        startInForeground();
        register();
        return START_STICKY;
    }

    private void startInForeground() {
        NotificationManager nm = getSystemService(NotificationManager.class);
        NotificationChannel ch = new NotificationChannel(CHANNEL, getString(R.string.notif_channel),
                NotificationManager.IMPORTANCE_LOW);
        ch.setShowBadge(false);
        ch.setSound(null, null);
        ch.enableVibration(false);
        nm.createNotificationChannel(ch);
        PendingIntent open = PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Notification n = new Notification.Builder(this, CHANNEL)
                .setSmallIcon(R.drawable.ic_notif)
                .setContentText(getString(R.string.notif_text))
                .setContentIntent(open)
                .setOngoing(true)
                .setShowWhen(false)
                .build();
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NOTIF_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(NOTIF_ID, n);
        }
    }

    private void register() {
        unregister();
        String action = Settings.trigger(this) == Trigger.UNLOCK
                ? Intent.ACTION_USER_PRESENT : Intent.ACTION_SCREEN_ON;
        registerReceiver(onScreen, new IntentFilter(action));
        receiver = onScreen;
    }

    private void unregister() {
        if (receiver == null) return;
        try {
            unregisterReceiver(receiver);
        } catch (IllegalArgumentException ignored) {
        }
        receiver = null;
    }

    @Override
    public void onDestroy() {
        unregister();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
