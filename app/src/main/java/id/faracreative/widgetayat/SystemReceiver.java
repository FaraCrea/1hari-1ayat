package id.faracreative.widgetayat;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Boot atau setelah app diperbarui: pasang ulang alarm dan service. */
public class SystemReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        Scheduler.apply(context);
        QuoteManager.maybeChange(context, Trigger.SRC_UPDATE);
        WidgetUpdater.refresh(context);
    }
}
