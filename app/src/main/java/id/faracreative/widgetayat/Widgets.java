package id.faracreative.widgetayat;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;

import java.util.Locale;

/** Menggambar widget dan menghitung panjang kutipan yang muat utuh. */
public final class Widgets {
    public static final String ACTION_NEXT = "id.faracreative.widgetayat.NEXT";
    private static final int PI_FLAGS = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;

    private static final int[][] LAYOUTS = {
            {R.layout.widget_f0_c, R.layout.widget_f0_s},
            {R.layout.widget_f1_c, R.layout.widget_f1_s},
            {R.layout.widget_f2_c, R.layout.widget_f2_s},
            {R.layout.widget_f3_c, R.layout.widget_f3_s},
            {R.layout.widget_f4_c, R.layout.widget_f4_s},
    };

    private Widgets() {}

    public static int[] ids(Context c) {
        return AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c, QuoteWidgetProvider.class));
    }

    public static boolean any(Context c) { return ids(c).length > 0; }

    /** {lebar, tinggi} widget dalam dp (lebar potret, tinggi maksimum). */
    public static int[] sizeDp(AppWidgetManager m, int id) {
        Bundle o = m.getAppWidgetOptions(id);
        int w = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250);
        int h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        if (h <= 0) h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 180);
        if (w <= 0) w = 250;
        return new int[]{w, h};
    }

    static boolean compact(int hDp) { return hDp < 120; }

    static final int TAG_SP = 10, SRC_SP = 10;

    /** Panjang kutipan terbesar yang muat utuh di widget ini (Fit.capacity, sama seperti 3.x, diuji). */
    static int weightFor(int wDp, int hDp, Appearance a) {
        boolean tag = a.showTag && !compact(hDp);
        return Fit.capacity(wDp, hDp, tag ? TAG_SP : 0, a.showSrc ? SRC_SP : 0, a.sizeSp);
    }

    /** {bobot maksimum terkecil dari semua widget, 1 bila ada widget yang menampilkan teks Arab}. */
    public static int[] limits(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int max = Integer.MAX_VALUE;
        int arab = 0;
        for (int id : ids(c)) {
            Appearance a = Appearance.load(c, id);
            int[] s = sizeDp(m, id);
            max = Math.min(max, weightFor(s[0], s[1], a));
            if (a.arab) arab = 1;
        }
        return new int[]{max, arab};
    }

    public static RemoteViews build(Context c, Quotes.Quote q, int wDp, int hDp, Appearance a, int widgetId) {
        int[] col = a.colors(c);
        boolean small = compact(hDp);
        RemoteViews rv = new RemoteViews(c.getPackageName(), LAYOUTS[a.font][a.center ? 0 : 1]);
        rv.setInt(R.id.w_bg, "setColorFilter", col[0]);
        rv.setInt(R.id.w_bg, "setImageAlpha", Math.round(a.opacity * 2.55f));

        if (q == null) {
            rv.setViewVisibility(R.id.w_tag, View.GONE);
            rv.setViewVisibility(R.id.w_arab, View.GONE);
            rv.setViewVisibility(R.id.w_src, View.GONE);
            rv.setViewVisibility(R.id.w_next, View.GONE);
            rv.setTextViewText(R.id.w_text, "Ketuk untuk memuat kutipan.");
            rv.setTextColor(R.id.w_text, col[1]);
        } else {
            boolean tag = a.showTag && !small;
            rv.setViewVisibility(R.id.w_tag, tag ? View.VISIBLE : View.GONE);
            rv.setTextViewText(R.id.w_tag, q.header().toUpperCase(Locale.ROOT));
            rv.setTextColor(R.id.w_tag, col[2]);

            boolean arab = a.arab && !q.arab.isEmpty();
            float sp = a.sizeSp;
            if (arab) {
                float asp = Math.round(sp * Fit.AR_SCALE);
                rv.setViewVisibility(R.id.w_arab, View.VISIBLE);
                rv.setTextViewText(R.id.w_arab, q.arab);
                rv.setTextColor(R.id.w_arab, col[1]);
                rv.setTextViewTextSize(R.id.w_arab, TypedValue.COMPLEX_UNIT_SP, asp);
            } else {
                rv.setViewVisibility(R.id.w_arab, View.GONE);
            }
            int maxLines = Fit.maxLines(arab ? q.arab.length() : 0, wDp, hDp, a.sizeSp,
                    tag ? TAG_SP : 0, a.showSrc ? SRC_SP : 0);
            rv.setTextViewText(R.id.w_text, q.text);
            rv.setTextColor(R.id.w_text, col[1]);
            rv.setTextViewTextSize(R.id.w_text, TypedValue.COMPLEX_UNIT_SP, sp);
            rv.setInt(R.id.w_text, "setMaxLines", maxLines);

            rv.setViewVisibility(R.id.w_src, a.showSrc ? View.VISIBLE : View.GONE);
            rv.setTextViewText(R.id.w_src, q.source.toUpperCase(Locale.ROOT));
            rv.setTextColor(R.id.w_src, col[3]);

            boolean btn = a.button && !small;
            rv.setViewVisibility(R.id.w_next, btn ? View.VISIBLE : View.GONE);
            rv.setInt(R.id.w_next, "setColorFilter", col[2]);
        }

        if (widgetId > 0) {
            Intent next = new Intent(c, QuoteWidgetProvider.class).setAction(ACTION_NEXT);
            PendingIntent piNext = PendingIntent.getBroadcast(c, widgetId * 10 + 9, next, PI_FLAGS);
            rv.setOnClickPendingIntent(R.id.w_next, piNext);
            if (q == null) {
                rv.setOnClickPendingIntent(R.id.w_root, piNext);
            } else if (a.tap != Prefs.TAP_NONE) {
                PendingIntent pi;
                int code = widgetId * 10 + a.tap;
                if (a.tap == Prefs.TAP_NEXT) pi = piNext;
                else if (a.tap == Prefs.TAP_APP) pi = PendingIntent.getActivity(c, code,
                        new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), PI_FLAGS);
                else pi = PendingIntent.getActivity(c, code,
                        new Intent(c, QuoteActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), PI_FLAGS);
                rv.setOnClickPendingIntent(R.id.w_root, pi);
            }
        }
        return rv;
    }

    /** Gambar ulang semua widget dengan kutipan aktif. */
    public static void updateAll(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        Quotes.Quote q = Engine.currentOrNull(c);
        for (int id : ids(c)) update(c, m, id, q);
    }

    public static void update(Context c, AppWidgetManager m, int id, Quotes.Quote q) {
        int[] s = sizeDp(m, id);
        try {
            m.updateAppWidget(id, build(c, q, s[0], s[1], Appearance.load(c, id), id));
        } catch (RuntimeException ignored) {
            // Widget sudah dihapus di antara pembacaan daftar dan pembaruan.
        }
    }

    public static void requestPin(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        if (m.isRequestPinAppWidgetSupported()) {
            m.requestPinAppWidget(new ComponentName(c, QuoteWidgetProvider.class), null, null);
        } else {
            Ui.toastLong(c, "Tekan lama layar utama → Widget → \"" + c.getString(R.string.app_name) + "\".");
        }
    }
}
