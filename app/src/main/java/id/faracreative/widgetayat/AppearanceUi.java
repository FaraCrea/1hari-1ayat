package id.faracreative.widgetayat;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RemoteViews;
import android.widget.TextView;

/** Pengatur tampilan widget dengan pratinjau langsung. widgetId 0 = bawaan semua widget. */
final class AppearanceUi {
    private AppearanceUi() {}

    static LinearLayout build(Activity a, int widgetId, Runnable onChange) {
        Appearance ap = Appearance.load(a, widgetId);
        LinearLayout box = Ui.vbox(a);

        FrameLayout stage = new FrameLayout(a);
        GradientDrawable wall = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF35506B, 0xFF6E5A7E, 0xFFB7826A});
        wall.setCornerRadius(Ui.dp(a, 20));
        stage.setBackground(wall);
        int pad = Ui.dp(a, 18);
        stage.setPadding(pad, pad, pad, pad);
        FrameLayout slot = new FrameLayout(a);
        stage.addView(slot, new FrameLayout.LayoutParams(-1, Ui.dp(a, 190)));
        box.addView(stage);
        TextView note = Ui.caption(a, "Pratinjau. Ukuran sebenarnya mengikuti besar widget di layar utama.");
        box.addView(note, Ui.lp(a, 6));

        Runnable[] refresh = new Runnable[1];
        refresh[0] = () -> {
            slot.removeAllViews();
            int wDp = Math.max(220, (int) ((a.getResources().getDisplayMetrics().widthPixels / a.getResources().getDisplayMetrics().density) - 36 - 36));
            RemoteViews rv = Widgets.build(a, Engine.current(a), wDp, 190, ap, -1);
            try {
                View v = rv.apply(a, slot);
                slot.addView(v, new FrameLayout.LayoutParams(-1, -1));
            } catch (RuntimeException e) {
                slot.addView(Ui.caption(a, "Pratinjau tidak tersedia."));
            }
        };
        Runnable save = () -> { ap.save(a, widgetId); refresh[0].run(); if (onChange != null) onChange.run(); };
        Runnable saveAndUpdate = () -> { save.run(); Widgets.updateAll(a); };

        box.addView(Ui.section(a, "Tema widget"));
        LinearLayout chips = Ui.hbox(a);
        TextView[] cs = new TextView[Appearance.THEME_NAMES.length];
        for (int i = 0; i < cs.length; i++) {
            final int k = i;
            cs[i] = Ui.chip(a, Appearance.THEME_NAMES[i], ap.theme == i, v -> {
                ap.theme = k;
                for (int j = 0; j < cs.length; j++) Ui.styleChip(cs[j], j == k);
                saveAndUpdate.run();
            });
            chips.addView(cs[i], Ui.wrap(a, i == 0 ? 0 : 8));
        }
        box.addView(Ui.chipRow(a, chips));

        LinearLayout c1 = Ui.card(a);
        c1.addView(Ui.slider(a, "Kepekatan latar", 0, 100, ap.opacity, v -> v + "%", v -> { ap.opacity = v; save.run(); }, () -> Widgets.updateAll(a)));
        c1.addView(Ui.caption(a, "0% = transparan penuh, 100% = pekat."));
        c1.addView(Ui.divider(a));
        c1.addView(Ui.slider(a, "Ukuran teks", 12, 28, ap.sizeSp, v -> v + " sp", v -> { ap.sizeSp = v; save.run(); }, () -> Widgets.updateAll(a)));
        c1.addView(Ui.caption(a, "Ukuran tetap untuk semua kutipan. Aplikasi memilih kutipan yang muat utuh; perbesar widget agar kutipan panjang ikut tampil."));
        box.addView(c1, Ui.lp(a, 14));

        box.addView(Ui.section(a, "Huruf"));
        LinearLayout c2 = Ui.card(a);
        Typeface[] faces = new Typeface[5];
        for (int i = 0; i < 5; i++) faces[i] = Ui.font(a, i);
        c2.addView(Ui.choices(a, Appearance.FONT_NAMES, faces, ap.font, i -> { ap.font = i; saveAndUpdate.run(); }));
        c2.addView(Ui.divider(a));
        c2.addView(Ui.text(a, "Perataan teks", 15.5f, Ui.pal(a).text, true));
        c2.addView(Ui.segmented(a, new String[]{"Tengah", "Kiri"}, ap.center ? 0 : 1, i -> { ap.center = i == 0; saveAndUpdate.run(); }), Ui.lp(a, 8));
        box.addView(c2);

        box.addView(Ui.section(a, "Tampilkan di widget"));
        LinearLayout c3 = Ui.card(a);
        c3.addView(Ui.switchRow(a, "Label tema", "Mis. Ayat · Sabar", ap.showTag, v -> { ap.showTag = v; saveAndUpdate.run(); }));
        c3.addView(Ui.switchRow(a, "Sumber", "Kitab, nomor, dan derajat", ap.showSrc, v -> { ap.showSrc = v; saveAndUpdate.run(); }));
        c3.addView(Ui.switchRow(a, "Teks Arab", "Butuh widget lebih besar. Di layar penuh teks Arab selalu ada.", ap.arab, v -> { ap.arab = v; saveAndUpdate.run(); }));
        c3.addView(Ui.switchRow(a, "Tombol ganti kecil", "Ikon ↻ di pojok untuk ganti kutipan", ap.button, v -> { ap.button = v; saveAndUpdate.run(); }));
        box.addView(c3);

        box.addView(Ui.section(a, "Saat widget diketuk"));
        LinearLayout c4 = Ui.card(a);
        c4.addView(Ui.choices(a, Appearance.TAP_NAMES, null, ap.tap, i -> { ap.tap = i; saveAndUpdate.run(); }));
        box.addView(c4);

        refresh[0].run();
        return box;
    }
}
