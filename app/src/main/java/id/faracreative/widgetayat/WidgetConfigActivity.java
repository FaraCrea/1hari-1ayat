package id.faracreative.widgetayat;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

/** Pengaturan satu widget (dibuka launcher saat widget dipasang atau lewat Setelan widget). */
public class WidgetConfigActivity extends Activity {
    private int id;

    @Override
    protected void onCreate(Bundle b) {
        Ui.theme(this);
        super.onCreate(b);
        id = getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
        if (id == AppWidgetManager.INVALID_APPWIDGET_ID) { finish(); return; }
        setResult(RESULT_OK, new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id));
        LinearLayout c = Ui.page(this, "Pengaturan widget ini");
        c.addView(Ui.caption(this, "Hanya berlaku untuk widget ini. Pengaturan bawaan semua widget ada di aplikasi."));
        if (Appearance.hasOwn(this, id)) {
            c.addView(Ui.button(this, "Kembalikan ke bawaan", 1, v -> {
                Appearance.clear(this, id);
                Widgets.updateAll(this);
                recreate();
            }), Ui.lp(this, 10));
        }
        c.addView(AppearanceUi.build(this, id, null), Ui.lp(this, 12));
        c.addView(Ui.button(this, "Selesai", 0, v -> finish()), Ui.lp(this, 22));
    }

    @Override
    protected void onPause() {
        super.onPause();
        Engine.current(this);
        Widgets.updateAll(this);
        Engine.apply(this);
    }
}
