package id.faracreative.widgetayat;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Komponen tampilan widget yang dipakai bersama oleh layar pengaturan (bawaan) dan konfigurasi per widget. */
final class AppearanceUi {
    static final int PREVIEW_H = 170;

    private AppearanceUi() {
    }

    /** Kotak pratinjau: widget sungguhan (RemoteViews) di atas latar mirip wallpaper agar transparansi terlihat. */
    static final class Preview {
        private final Context c;
        private final FrameLayout host;
        final View view;

        Preview(Context c) {
            this.c = c;
            FrameLayout wall = new FrameLayout(c);
            GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                    new int[]{0xFF0B1E2B, 0xFF1F4E5F, 0xFFB5651D});
            g.setCornerRadius(Ui.dp(c, 20));
            wall.setBackground(g);
            wall.setPadding(Ui.dp(c, 12), Ui.dp(c, 12), Ui.dp(c, 12), Ui.dp(c, 12));
            host = new FrameLayout(c);
            wall.addView(host, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    Ui.dp(c, PREVIEW_H)));
            view = wall;
        }

        void render(Appearance a) {
            host.removeAllViews();
            Quotes.Quote q = QuoteManager.current(c);
            if (q == null) return;
            int wDp = c.getResources().getConfiguration().screenWidthDp - 36 - 24;
            try {
                View v = WidgetUpdater.build(c, q, wDp, PREVIEW_H, a, 0).apply(c, host);
                host.addView(v, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));
            } catch (RuntimeException e) {
                host.addView(Ui.text(c, q.text, 14, Ui.TEXT, false));
            }
        }
    }

    /**
     * Kartu-kartu pengaturan tampilan dan aksi ketuk. Mengubah {@code a} di tempat lalu memanggil {@code onChange}
     * (penyimpan/penyegar ditentukan pemanggil).
     */
    static View build(Context c, Appearance a, Runnable onChange) {
        LinearLayout col = new LinearLayout(c);
        col.setOrientation(LinearLayout.VERTICAL);

        // ---- Tampilan
        col.addView(Ui.section(c, "Tampilan widget"));
        LinearLayout c1 = Ui.card(c);
        c1.addView(Ui.labelBlock(c, "Tema", null));
        c1.addView(Ui.segmented(c, new String[]{"Gelap", "Terang"}, a.theme, i -> {
            a.theme = i;
            onChange.run();
        }), Ui.lp(c, 8));
        c1.addView(Ui.divider(c));

        TextView opacityLabel = Ui.text(c, "", 15, Ui.TEXT, false);
        Runnable setOpacityLabel = () -> opacityLabel.setText(
                "Transparansi latar: " + (100 - a.opacity) + "%  (kepekatan " + a.opacity + "%)");
        setOpacityLabel.run();
        c1.addView(opacityLabel);
        c1.addView(Ui.seek(c, 100, a.opacity, p -> {
            a.opacity = p;
            setOpacityLabel.run();
        }, onChange));
        c1.addView(Ui.text(c, "0% = transparan penuh, 100% = pekat.", 12, Ui.MUTED, false));
        c1.addView(Ui.divider(c));

        TextView sizeLabel = Ui.text(c, "", 15, Ui.TEXT, false);
        Runnable setSizeLabel = () -> sizeLabel.setText("Ukuran teks: " + a.sizeSp + " sp");
        setSizeLabel.run();
        c1.addView(sizeLabel);
        c1.addView(Ui.seek(c, Appearance.MAX_SP - Appearance.MIN_SP, a.sizeSp - Appearance.MIN_SP, p -> {
            a.sizeSp = p + Appearance.MIN_SP;
            setSizeLabel.run();
        }, onChange));
        c1.addView(Ui.text(c, "Ukuran tetap untuk semua kutipan. Teks yang tidak muat dipotong (…); perbesar widget "
                + "bila perlu.", 12, Ui.MUTED, false));
        c1.addView(Ui.divider(c));

        c1.addView(Ui.labelBlock(c, "Huruf", "Dipakai untuk terjemah di widget dan layar penuh."));
        View fonts = Ui.choices(c, Appearance.FONT_NAMES, Fonts.all(c), a.font, i -> {
            a.font = i;
            onChange.run();
        });
        c1.addView(fonts, Ui.lp(c, 4));
        c1.addView(Ui.divider(c));

        c1.addView(Ui.labelBlock(c, "Perataan teks", null));
        c1.addView(Ui.segmented(c, new String[]{"Tengah", "Kiri"}, a.center ? 0 : 1, i -> {
            a.center = i == 0;
            onChange.run();
        }), Ui.lp(c, 8));
        col.addView(c1);

        // ---- Elemen
        col.addView(Ui.section(c, "Tampilkan di widget"), Ui.lp(c, 24));
        LinearLayout c2 = Ui.card(c);
        c2.addView(Ui.switchRow(c, "Label tema (mis. Ayat · Sabar)", a.showTag, on -> {
            a.showTag = on;
            onChange.run();
        }));
        c2.addView(Ui.switchRow(c, "Sumber (kitab, nomor, derajat)", a.showSrc, on -> {
            a.showSrc = on;
            onChange.run();
        }));
        c2.addView(Ui.switchRow(c, "Teks Arab", a.arab, on -> {
            a.arab = on;
            onChange.run();
        }));
        c2.addView(Ui.text(c, "Teks Arab selalu ada di layar penuh. Di widget butuh ruang lebih besar.", 12,
                Ui.MUTED, false));
        col.addView(c2);

        // ---- Aksi ketuk
        col.addView(Ui.section(c, "Saat widget diketuk"), Ui.lp(c, 24));
        LinearLayout c3 = Ui.card(c);
        c3.addView(Ui.choices(c, new String[]{
                "Ganti kutipan",
                "Buka layar penuh",
                "Buka aplikasi (pengaturan)",
                "Tidak ada aksi"
        }, a.tap, i -> {
            a.tap = i;
            onChange.run();
        }));
        col.addView(c3);
        return col;
    }
}
