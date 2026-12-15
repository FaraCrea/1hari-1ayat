package id.faracreative.widgetayat;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

import java.util.function.IntConsumer;

/** Komponen UI kecil yang dibangun lewat kode: kartu, pilihan segmen, baris sakelar, penggeser. */
final class Ui {
    static final int BG = 0xFF101418;
    static final int CARD = 0xFF1B2128;
    static final int TRACK = 0xFF12171C;
    static final int TEXT = 0xFFEDE9E0;
    static final int MUTED = 0xFF9AA3AD;
    static final int GOLD = 0xFFE5C07B;

    private Ui() {
    }

    static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    static GradientDrawable round(int color, float radiusDp, Context c) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(c, radiusDp));
        return d;
    }

    static TextView text(Context c, String s, int sp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    static LinearLayout.LayoutParams lp(Context c, int topDp) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        p.topMargin = dp(c, topDp);
        return p;
    }

    /** Judul bagian kecil berwarna emas, di atas kartu. */
    static TextView section(Context c, String title) {
        TextView t = text(c, title.toUpperCase(), 12, GOLD, true);
        t.setLetterSpacing(0.1f);
        t.setPadding(dp(c, 4), 0, 0, dp(c, 8));
        return t;
    }

    static LinearLayout card(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackground(round(CARD, 18, c));
        l.setPadding(dp(c, 16), dp(c, 14), dp(c, 16), dp(c, 14));
        return l;
    }

    /** Judul baris + keterangan kecil di bawahnya. */
    static LinearLayout labelBlock(Context c, String title, String hint) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.addView(text(c, title, 15, TEXT, false));
        if (hint != null && !hint.isEmpty()) {
            TextView h = text(c, hint, 12, MUTED, false);
            h.setPadding(0, dp(c, 2), 0, 0);
            l.addView(h);
        }
        return l;
    }

    /** Pilihan segmen bergaya "chip": satu pilihan aktif, emas. */
    static View segmented(Context c, String[] labels, int selected, IntConsumer onSelect) {
        LinearLayout track = new LinearLayout(c);
        track.setOrientation(LinearLayout.HORIZONTAL);
        track.setBackground(round(TRACK, 12, c));
        track.setPadding(dp(c, 3), dp(c, 3), dp(c, 3), dp(c, 3));
        TextView[] chips = new TextView[labels.length];
        for (int i = 0; i < labels.length; i++) {
            TextView t = text(c, labels[i], 13, MUTED, false);
            t.setGravity(Gravity.CENTER);
            t.setPadding(dp(c, 4), dp(c, 10), dp(c, 4), dp(c, 10));
            t.setSingleLine(true);
            chips[i] = t;
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            track.addView(t, p);
        }
        int[] cur = {selected};
        Runnable paint = () -> {
            for (int i = 0; i < chips.length; i++) {
                boolean on = i == cur[0];
                chips[i].setBackground(on ? round(GOLD, 10, c) : null);
                chips[i].setTextColor(on ? BG : MUTED);
                chips[i].setTypeface(on ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            }
        };
        paint.run();
        for (int i = 0; i < chips.length; i++) {
            final int idx = i;
            chips[i].setOnClickListener(v -> {
                if (cur[0] == idx) return;
                cur[0] = idx;
                paint.run();
                onSelect.accept(idx);
            });
        }
        return track;
    }

    /** Daftar pilihan vertikal (satu aktif) dengan titik penanda di kiri. */
    static View choices(Context c, String[] labels, int selected, IntConsumer onSelect) {
        return choices(c, labels, null, selected, onSelect);
    }

    /** Seperti {@link #choices(Context, String[], int, IntConsumer)}; {@code faces} (opsional) memberi huruf tiap baris. */
    static View choices(Context c, String[] labels, Typeface[] faces, int selected, IntConsumer onSelect) {
        LinearLayout col = new LinearLayout(c);
        col.setOrientation(LinearLayout.VERTICAL);
        TextView[] rows = new TextView[labels.length];
        int[] cur = {selected};
        Runnable paint = () -> {
            for (int i = 0; i < rows.length; i++) {
                boolean on = i == cur[0];
                rows[i].setText((on ? "●  " : "○  ") + labels[i]);
                rows[i].setTextColor(on ? GOLD : TEXT);
                Typeface base = faces != null && faces[i] != null ? faces[i] : Typeface.DEFAULT;
                rows[i].setTypeface(base, on ? Typeface.BOLD : Typeface.NORMAL);
            }
        };
        for (int i = 0; i < labels.length; i++) {
            TextView t = text(c, labels[i], 15, TEXT, false);
            t.setPadding(dp(c, 2), dp(c, 11), dp(c, 2), dp(c, 11));
            rows[i] = t;
            final int idx = i;
            t.setOnClickListener(v -> {
                if (cur[0] == idx) return;
                cur[0] = idx;
                paint.run();
                onSelect.accept(idx);
            });
            col.addView(t);
        }
        paint.run();
        return col;
    }

    static Switch switchRow(Context c, String title, boolean checked, java.util.function.Consumer<Boolean> onChange) {
        Switch s = new Switch(c);
        s.setText(title);
        s.setTextSize(15);
        s.setTextColor(TEXT);
        s.setChecked(checked);
        s.setPadding(0, dp(c, 6), 0, dp(c, 6));
        s.setThumbTintList(new ColorStateList(new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{GOLD, 0xFFB8BEC6}));
        s.setTrackTintList(new ColorStateList(new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{0x66E5C07B, 0xFF3A424B}));
        s.setOnCheckedChangeListener((v, on) -> {
            if (v.isPressed()) onChange.accept(on);
        });
        return s;
    }

    static SeekBar seek(Context c, int max, int progress, java.util.function.IntConsumer onLive, Runnable onDone) {
        SeekBar s = new SeekBar(c);
        s.setMax(max);
        s.setProgress(progress);
        s.setProgressTintList(ColorStateList.valueOf(GOLD));
        s.setThumbTintList(ColorStateList.valueOf(GOLD));
        s.setProgressBackgroundTintList(ColorStateList.valueOf(0xFF3A424B));
        s.setPadding(dp(c, 8), dp(c, 8), dp(c, 8), dp(c, 8));
        s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar b, int p, boolean user) {
                if (user) onLive.accept(p);
            }

            @Override
            public void onStartTrackingTouch(SeekBar b) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar b) {
                onDone.run();
            }
        });
        return s;
    }

    static Button button(Context c, String s, boolean primary, View.OnClickListener l) {
        Button b = new Button(c);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextSize(14);
        b.setTextColor(primary ? BG : GOLD);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setStateListAnimator(null);
        GradientDrawable d = round(primary ? GOLD : 0x00000000, 12, c);
        if (!primary) d.setStroke(dp(c, 1), 0x66E5C07B);
        b.setBackground(d);
        b.setPadding(dp(c, 14), dp(c, 12), dp(c, 14), dp(c, 12));
        b.setOnClickListener(l);
        return b;
    }

    /** Baris pilihan yang membuka dialog pilih satu (untuk daftar panjang). */
    static TextView pickRow(Context c, String title, String[] labels, int selected, IntConsumer onSelect) {
        TextView t = text(c, labels[selected] + "  ▾", 15, GOLD, true);
        t.setBackground(round(TRACK, 12, c));
        t.setPadding(dp(c, 14), dp(c, 12), dp(c, 14), dp(c, 12));
        t.setOnClickListener(v -> new android.app.AlertDialog.Builder(c)
                .setTitle(title)
                .setSingleChoiceItems(labels, indexOfText(t, labels), (d, which) -> {
                    t.setText(labels[which] + "  ▾");
                    onSelect.accept(which);
                    d.dismiss();
                }).show());
        return t;
    }

    private static int indexOfText(TextView t, String[] labels) {
        String cur = t.getText().toString().replace("  ▾", "");
        for (int i = 0; i < labels.length; i++) if (labels[i].equals(cur)) return i;
        return 0;
    }

    static View divider(Context c) {
        View v = new View(c);
        v.setBackgroundColor(Color.argb(30, 255, 255, 255));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        p.topMargin = dp(c, 10);
        p.bottomMargin = dp(c, 10);
        v.setLayoutParams(p);
        return v;
    }
}
