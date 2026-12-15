package id.faracreative.widgetayat;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        PendingWork.run(this, () -> Engine.maybeChange(c, Engine.REASON_ALARM));
    }
}
