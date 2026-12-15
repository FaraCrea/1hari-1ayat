package id.faracreative.widgetayat;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Setelah HP dinyalakan ulang atau aplikasi diperbarui: pasang lagi jadwal dan gambar ulang widget. */
public class SystemReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        PendingWork.run(this, () -> {
            Engine.apply(c);
            if (!Engine.maybeChange(c, Trigger.SRC_UPDATE)) Widgets.updateAll(c);
        });
    }
}
