package id.faracreative.widgetayat;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;

/**
 * Pengaturan satu widget (tampilan dan aksi ketuk): dibuka saat widget ditambahkan dan, di launcher yang mendukung,
 * lewat "Setelan" pada tekan-lama widget. Widget yang sudah diatur sendiri tidak ikut berubah bila bawaan diganti.
 */
public class WidgetConfigActivity extends Activity {
    private int widgetId;
    private Appearance ap;
    private AppearanceUi.Preview preview;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        widgetId = getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
        setResult(RESULT_CANCELED, new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId));
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish();
            return;
        }
        getWindow().setStatusBarColor(Ui.BG);
        getWindow().setNavigationBarColor(Ui.BG);
        ap = Appearance.load(this, widgetId);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(Ui.dp(this, 18), Ui.dp(this, 28), Ui.dp(this, 18), Ui.dp(this, 32));
        root.addView(Ui.text(this, "Pengaturan widget ini", 24, Ui.TEXT, true));
        root.addView(Ui.text(this, "Hanya berlaku untuk widget ini. Pengaturan bawaan semua widget ada di aplikasi.",
                13, Ui.MUTED, false), Ui.lp(this, 4));

        preview = new AppearanceUi.Preview(this);
        LinearLayout sticky = new LinearLayout(this);
        sticky.setOrientation(LinearLayout.VERTICAL);
        sticky.setBackgroundColor(Ui.BG);
        sticky.setPadding(Ui.dp(this, 18), Ui.dp(this, 32), Ui.dp(this, 18), Ui.dp(this, 8));
        sticky.addView(preview.view);
        preview.render(ap);

        root.addView(AppearanceUi.build(this, ap, () -> {
            ap.save(this, widgetId);
            preview.render(ap);
            WidgetUpdater.refresh(this);
        }), Ui.lp(this, 24));

        root.addView(Ui.button(this, "Selesai", true, v -> done()), Ui.lp(this, 24));

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(Ui.BG);
        sv.addView(root, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(Ui.BG);
        page.addView(sticky, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        page.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        setContentView(page);
    }

    private void done() {
        ap.save(this, widgetId);
        WidgetUpdater.refresh(this);
        Scheduler.apply(this);
        setResult(RESULT_OK, new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId));
        finish();
    }
}
