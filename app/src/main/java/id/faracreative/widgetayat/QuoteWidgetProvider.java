package id.faracreative.widgetayat;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

public class QuoteWidgetProvider extends AppWidgetProvider {
    @Override
    public void onReceive(Context c, Intent i) {
        if (Widgets.ACTION_NEXT.equals(i.getAction())) {
            PendingWork.run(this, () -> Engine.change(c));
            return;
        }
        super.onReceive(c, i);
    }

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        PendingWork.run(this, () -> {
            Engine.maybeChange(c, Trigger.SRC_UPDATE);
            Quotes.Quote q = Engine.current(c);
            for (int id : ids) Widgets.update(c, m, id, q);
            Engine.apply(c);
        });
    }

    @Override
    public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle b) {
        PendingWork.run(this, () -> Widgets.update(c, m, id, Engine.current(c)));
    }

    @Override
    public void onDeleted(Context c, int[] ids) {
        for (int id : ids) Appearance.clear(c, id);
    }

    @Override
    public void onEnabled(Context c) { Engine.apply(c); }

    @Override
    public void onDisabled(Context c) { Engine.apply(c); }
}
