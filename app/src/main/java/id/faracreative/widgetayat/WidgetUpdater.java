package id.faracreative.widgetayat;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;

import java.util.Locale;

/** Menggambar widget. Dipanggil hanya saat kutipan berganti atau widget dipasang/diubah. */
final class WidgetUpdater {
    static final String ACTION_NEXT = "id.faracreative.widgetayat.NEXT";

    static final int TAG_SP = 10;
    static final int SRC_SP = 10;

    private WidgetUpdater() {
    }

    static int[] ids(Context c) {
        return AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c, QuoteWidgetProvider.class));
    }

    static boolean hasWidgets(Context c) {
        return ids(c).length > 0;
    }

    static void refresh(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = ids(c);
        if (ids.length == 0) return;
        Quotes.Quote q = QuoteManager.current(c);
        if (q == null) return;
        for (int id : ids) refreshOne(c, m, id, q);
    }

    static void refreshOne(Context c, AppWidgetManager m, int id, Quotes.Quote q) {
        int[] s = QuoteManager.sizeDp(m, id);
        m.updateAppWidget(id, build(c, q, s[0], s[1], Appearance.load(c, id), id));
    }

    private static int layoutFor(Appearance a) {
        int[][] ids = {
                {R.layout.widget_f0_c, R.layout.widget_f0_s},
                {R.layout.widget_f1_c, R.layout.widget_f1_s},
                {R.layout.widget_f2_c, R.layout.widget_f2_s},
                {R.layout.widget_f3_c, R.layout.widget_f3_s},
                {R.layout.widget_f4_c, R.layout.widget_f4_s},
        };
        return ids[a.font][a.center ? 0 : 1];
    }

    private static int alphaOf(int opacityPct) {
        return Math.round(opacityPct * 2.55f);
    }

    /**
     * RemoteViews widget. {@code widgetId <= 0} dipakai untuk pratinjau di layar pengaturan (tanpa aksi ketuk).
     * Ukuran huruf TETAP; teks yang tidak muat dipotong dengan "…".
     */
    static RemoteViews build(Context c, Quotes.Quote q, int wDp, int hDp, Appearance a, int widgetId) {
        boolean dark = a.theme == Appearance.THEME_DARK;
        int bg = dark ? 0xFF101418 : 0xFFF7F3EA;
        int text = dark ? 0xFFF5F2EA : 0xFF1B1F24;
        int accent = dark ? 0xFFE5C07B : 0xFF8A6A1F;

        boolean arabOn = a.arab && !q.arab.isEmpty();
        int arLen = arabOn ? q.arab.length() : 0;
        int tagSp = a.showTag ? TAG_SP : 0, srcSp = a.showSrc ? SRC_SP : 0;
        int lines = Fit.maxLines(arLen, wDp, hDp, a.sizeSp, tagSp, srcSp);

        RemoteViews v = new RemoteViews(c.getPackageName(), layoutFor(a));
        v.setInt(R.id.bg, "setColorFilter", bg);
        v.setInt(R.id.bg, "setImageAlpha", alphaOf(a.opacity));

        v.setViewVisibility(R.id.tag, a.showTag ? View.VISIBLE : View.GONE);
        v.setTextViewText(R.id.tag, q.header().toUpperCase(Locale.ROOT));
        v.setTextColor(R.id.tag, accent);

        v.setTextViewText(R.id.text, q.text);
        v.setTextColor(R.id.text, text);
        v.setTextViewTextSize(R.id.text, TypedValue.COMPLEX_UNIT_SP, a.sizeSp);
        v.setInt(R.id.text, "setMaxLines", lines);

        v.setViewVisibility(R.id.source, a.showSrc ? View.VISIBLE : View.GONE);
        v.setTextViewText(R.id.source, q.source.toUpperCase(Locale.ROOT));
        v.setTextColor(R.id.source, accent);

        v.setViewVisibility(R.id.ar, arabOn ? View.VISIBLE : View.GONE);
        if (arabOn) {
            v.setTextViewText(R.id.ar, q.arab);
            v.setTextColor(R.id.ar, text);
            v.setTextViewTextSize(R.id.ar, TypedValue.COMPLEX_UNIT_SP, Math.round(a.sizeSp * Fit.AR_SCALE));
        }

        if (widgetId > 0 && a.tap != Appearance.TAP_NONE) {
            int flags = PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT;
            int rc = widgetId * 10 + a.tap;
            PendingIntent pi;
            if (a.tap == Appearance.TAP_NEXT) {
                Intent next = new Intent(c, QuoteWidgetProvider.class).setAction(ACTION_NEXT);
                pi = PendingIntent.getBroadcast(c, rc, next, flags);
            } else if (a.tap == Appearance.TAP_APP) {
                pi = PendingIntent.getActivity(c, rc, new Intent(c, MainActivity.class), flags);
            } else {
                pi = PendingIntent.getActivity(c, rc, new Intent(c, QuoteActivity.class), flags);
            }
            v.setOnClickPendingIntent(R.id.root, pi);
        }
        return v;
    }
}
