package id.faracreative.widgetayat;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Tombol pada notifikasi pengingat harian. */
public class ActionReceiver extends BroadcastReceiver {
    static final String FAV = "id.faracreative.widgetayat.FAV";
    static final String TO_WIDGET = "id.faracreative.widgetayat.TO_WIDGET";

    @Override
    public void onReceive(Context c, Intent i) {
        int idx = i.getIntExtra("index", -1);
        PendingWork.run(this, () -> {
            Quotes.Quote q = Store.get(c, idx);
            if (q == null) return;
            if (FAV.equals(i.getAction())) {
                java.util.HashSet<String> f = Prefs.set(c, "favs");
                f.add(q.key());
                Prefs.p(c).edit().putStringSet("favs", f).apply();
            } else if (TO_WIDGET.equals(i.getAction())) {
                Engine.show(c, q, true);
            }
            ((NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(DailyReceiver.NOTIF_ID);
        });
    }
}
