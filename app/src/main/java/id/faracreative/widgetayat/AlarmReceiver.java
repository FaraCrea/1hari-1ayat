package id.faracreative.widgetayat;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Alarm berkala: mode jam/harian, atau cadangan bila service layar mati. */
public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (QuoteManager.maybeChange(context, Trigger.SRC_ALARM)) WidgetUpdater.refresh(context);
    }
}
