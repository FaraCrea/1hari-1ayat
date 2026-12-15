package id.faracreative.widgetayat;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

public class QuoteWidgetProvider extends AppWidgetProvider {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (WidgetUpdater.ACTION_NEXT.equals(intent.getAction())) {
            QuoteManager.change(context);
            WidgetUpdater.refresh(context);
            return;
        }
        super.onReceive(context, intent);
    }

    @Override
    public void onEnabled(Context context) {
        Scheduler.apply(context);
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        // Mode jam/harian: pastikan tidak basi bila alarm tertunda. Mode layar tidak berganti di sini.
        QuoteManager.maybeChange(context, Trigger.SRC_UPDATE);
        WidgetUpdater.refresh(context);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager manager, int id, Bundle options) {
        WidgetUpdater.refresh(context);
    }

    @Override
    public void onDeleted(Context context, int[] ids) {
        for (int id : ids) Appearance.clear(context, id);
    }

    @Override
    public void onDisabled(Context context) {
        Scheduler.apply(context);
    }
}
