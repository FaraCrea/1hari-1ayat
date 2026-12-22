package id.faracreative.widgetayat;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.function.Consumer;
import java.util.function.IntConsumer;

/** Sistem desain: palet terang/gelap, tipografi, dan komponen yang dipakai semua layar. */
public final class Ui {
    private Ui() {}

    /** Palet warna aktif. */
    public static final class Pal {
        public final boolean dark;
        public final int bg, surface, surface2, line, text, text2, muted, accent, onAccent, accent2, danger, soft;
        Pal(boolean d) {
            dark = d;
            if (d) {
                bg = 0xFF0E1513; surface = 0xFF16201D; surface2 = 0xFF1E2A26; line = 0xFF2A3833;
                text = 0xFFF2EEE3; text2 = 0xFFBAC4BE; muted = 0xFF7F8C86;
                accent = 0xFFE2B866; onAccent = 0xFF1C1508; accent2 = 0xFF4FB38C; danger = 0xFFE57A6E;
                soft = 0x26E2B866;
            } else {
                bg = 0xFFF7F4EC; surface = 0xFFFFFFFF; surface2 = 0xFFEFEADD; line = 0xFFE2DCCB;
                text = 0xFF1B2420; text2 = 0xFF4A5650; muted = 0xFF7D857F;
                accent = 0xFF1F6B52; onAccent = 0xFFFFFFFF; accent2 = 0xFFB07D1F; danger = 0xFFB3402F;
                soft = 0x1F1F6B52;
            }
        }
    }

    private static Pal cached;
    private static int cachedKey = -1;

    public static boolean isDark(Context c) {
        int t = Prefs.appTheme(c);
        if (t == 1) return false;
        if (t == 2) return true;
        int night = c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return night != Configuration.UI_MODE_NIGHT_NO;
    }

    public static Pal pal(Context c) {
        boolean d = isDark(c);
        int key = d ? 1 : 0;
        if (cached == null || cachedKey != key) { cached = new Pal(d); cachedKey = key; }
        return cached;
    }

    /** Dipanggil di awal onCreate setiap Activity, sebelum super.onCreate. */
    public static void theme(Activity a) {
        Pal p = pal(a);
        a.setTheme(p.dark ? R.style.AppTheme : R.style.AppTheme_Light);
        Window w = a.getWindow();
        w.setStatusBarColor(p.bg);
        w.setNavigationBarColor(p.bg);
        int flags = 0;
        if (!p.dark) flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        w.getDecorView().setSystemUiVisibility(flags);
        w.getDecorView().setBackgroundColor(p.bg);
    }

    public static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics()));
    }

    // ---------- Huruf ----------
    private static final Typeface[] FONTS = new Typeface[8];

    /** 0 sistem sans, 1 serif sistem, 2 Lora, 3 Nunito Sans, 4 Literata, 5 Amiri Quran, 6 Amiri, 7 sistem Arab. */
    public static synchronized Typeface font(Context c, int i) {
        if (FONTS[i] != null) return FONTS[i];
        Typeface t;
        try {
            switch (i) {
                case 1: t = Typeface.SERIF; break;
                case 2: t = c.getResources().getFont(R.font.lora); break;
                case 3: t = c.getResources().getFont(R.font.nunito_sans); break;
                case 4: t = c.getResources().getFont(R.font.literata); break;
                case 5: t = c.getResources().getFont(R.font.amiri_quran); break;
                case 6: t = c.getResources().getFont(R.font.amiri); break;
                case 7: t = Typeface.SERIF; break;
                default: t = Typeface.SANS_SERIF;
            }
        } catch (Exception e) {
            t = i == 0 ? Typeface.SANS_SERIF : Typeface.SERIF;
        }
        FONTS[i] = t;
        return t;
    }

    public static Typeface body(Context c) { return font(c, 3); }
    public static Typeface display(Context c) { return font(c, 4); }
    public static Typeface arab(Context c) { return font(c, new int[]{5, 6, 7}[Prefs.arabFont(c)]); }

    // ---------- Bentuk ----------
    public static GradientDrawable round(int color, float radiusDp, Context c) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(c, radiusDp));
        return g;
    }

    public static GradientDrawable outline(int fill, int stroke, float radiusDp, Context c) {
        GradientDrawable g = round(fill, radiusDp, c);
        g.setStroke(dp(c, 1), stroke);
        return g;
    }

    public static RippleDrawable ripple(Context c, android.graphics.drawable.Drawable content, float radiusDp) {
        Pal p = pal(c);
        int rc = p.dark ? 0x33FFFFFF : 0x22000000;
        return new RippleDrawable(ColorStateList.valueOf(rc), content, round(Color.BLACK, radiusDp, c));
    }

    public static LinearLayout.LayoutParams lp(Context c, int topDp) {
        LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(-1, -2);
        l.topMargin = dp(c, topDp);
        return l;
    }

    public static LinearLayout.LayoutParams wrap(Context c, int leftDp) {
        LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(-2, -2);
        l.leftMargin = dp(c, leftDp);
        return l;
    }

    public static LinearLayout.LayoutParams weight(float w, int leftDp, Context c) {
        LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(0, -2, w);
        l.leftMargin = dp(c, leftDp);
        return l;
    }

    public static LinearLayout vbox(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    public static LinearLayout hbox(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    // ---------- Teks ----------
    public static TextView text(Context c, CharSequence s, float sp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setTypeface(body(c), bold ? Typeface.BOLD : Typeface.NORMAL);
        t.setLineSpacing(0, 1.18f);
        return t;
    }

    public static TextView title(Context c, CharSequence s, float sp) {
        TextView t = text(c, s, sp, pal(c).text, false);
        t.setTypeface(display(c), Typeface.BOLD);
        t.setLineSpacing(0, 1.1f);
        return t;
    }

    public static TextView body(Context c, CharSequence s) { return text(c, s, 15, pal(c).text2, false); }

    public static TextView caption(Context c, CharSequence s) { return text(c, s, 13, pal(c).muted, false); }

    /** Label kecil berhuruf kapital di atas kelompok. */
    public static TextView section(Context c, String s) {
        TextView t = text(c, s.toUpperCase(java.util.Locale.ROOT), 12, pal(c).accent, true);
        t.setLetterSpacing(0.12f);
        t.setPadding(dp(c, 4), dp(c, 22), dp(c, 4), dp(c, 8));
        return t;
    }

    // ---------- Komponen ----------
    public static LinearLayout card(Context c) {
        LinearLayout l = vbox(c);
        Pal p = pal(c);
        l.setBackground(outline(p.surface, p.line, 18, c));
        l.setPadding(dp(c, 18), dp(c, 14), dp(c, 18), dp(c, 14));
        return l;
    }

    public static View divider(Context c) {
        View v = new View(c);
        v.setBackgroundColor(pal(c).line);
        LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(-1, Math.max(1, dp(c, 1) / 2 + 1));
        l.topMargin = dp(c, 10);
        l.bottomMargin = dp(c, 10);
        v.setLayoutParams(l);
        return v;
    }

    /** style: 0 utama (terisi), 1 garis, 2 teks saja. */
    public static TextView button(Context c, String label, int style, View.OnClickListener on) {
        Pal p = pal(c);
        TextView b = text(c, label, 15, style == 0 ? p.onAccent : p.accent, true);
        b.setGravity(Gravity.CENTER);
        b.setMinHeight(dp(c, 46));
        b.setPadding(dp(c, 18), dp(c, 10), dp(c, 18), dp(c, 10));
        android.graphics.drawable.Drawable bg = style == 0 ? round(p.accent, 23, c)
                : style == 1 ? outline(0, p.line, 23, c) : round(0, 23, c);
        b.setBackground(ripple(c, bg, 23));
        b.setClickable(true);
        b.setFocusable(true);
        b.setOnClickListener(on);
        return b;
    }

    /** Tombol ikon bulat dengan label di bawahnya (untuk baris aksi). */
    public static LinearLayout action(Context c, int icon, String label, View.OnClickListener on) {
        Pal p = pal(c);
        LinearLayout l = vbox(c);
        l.setGravity(Gravity.CENTER_HORIZONTAL);
        l.setPadding(dp(c, 4), dp(c, 8), dp(c, 4), dp(c, 8));
        android.widget.ImageView iv = new android.widget.ImageView(c);
        iv.setImageResource(icon);
        iv.setImageTintList(ColorStateList.valueOf(p.text));
        iv.setBackground(round(p.surface2, 24, c));
        int pad = dp(c, 12);
        iv.setPadding(pad, pad, pad, pad);
        l.addView(iv, new LinearLayout.LayoutParams(dp(c, 48), dp(c, 48)));
        TextView t = text(c, label, 12, p.text2, false);
        t.setGravity(Gravity.CENTER);
        t.setMaxLines(1);
        t.setEllipsize(TextUtils.TruncateAt.END);
        l.addView(t, lp(c, 6));
        l.setBackground(ripple(c, round(0, 14, c), 14));
        l.setClickable(true);
        l.setFocusable(true);
        l.setOnClickListener(on);
        l.setContentDescription(label);
        return l;
    }

    public static TextView chip(Context c, String label, boolean on, View.OnClickListener l) {
        Pal p = pal(c);
        TextView t = text(c, label, 13, on ? p.onAccent : p.text2, on);
        t.setPadding(dp(c, 14), dp(c, 7), dp(c, 14), dp(c, 7));
        t.setBackground(ripple(c, on ? round(p.accent, 16, c) : outline(p.surface, p.line, 16, c), 16));
        t.setOnClickListener(l);
        t.setMaxLines(1);
        return t;
    }

    public static void styleChip(TextView t, boolean on) {
        Context c = t.getContext();
        Pal p = pal(c);
        t.setTextColor(on ? p.onAccent : p.text2);
        t.setTypeface(body(c), on ? Typeface.BOLD : Typeface.NORMAL);
        t.setBackground(ripple(c, on ? round(p.accent, 16, c) : outline(p.surface, p.line, 16, c), 16));
        t.setSelected(on);
    }

    /** Baris berlabel yang bisa diketuk, dengan teks kecil di bawah dan tanda panah. */
    public static LinearLayout row(Context c, int icon, String title, String sub, View.OnClickListener on) {
        Pal p = pal(c);
        LinearLayout r = hbox(c);
        r.setPadding(dp(c, 2), dp(c, 10), dp(c, 2), dp(c, 10));
        if (icon != 0) {
            android.widget.ImageView iv = new android.widget.ImageView(c);
            iv.setImageResource(icon);
            iv.setImageTintList(ColorStateList.valueOf(p.accent));
            iv.setBackground(round(p.soft, 12, c));
            int pad = dp(c, 8);
            iv.setPadding(pad, pad, pad, pad);
            r.addView(iv, new LinearLayout.LayoutParams(dp(c, 38), dp(c, 38)));
        }
        LinearLayout col = vbox(c);
        TextView t = text(c, title, 15.5f, p.text, true);
        col.addView(t);
        if (sub != null && !sub.isEmpty()) {
            TextView s = text(c, sub, 13, p.muted, false);
            col.addView(s, lp(c, 2));
        }
        r.addView(col, weight(1, icon != 0 ? 14 : 0, c));
        if (on != null) {
            TextView ch = text(c, "›", 22, p.muted, false);
            r.addView(ch, wrap(c, 8));
            r.setBackground(ripple(c, round(0, 12, c), 12));
            r.setClickable(true);
            r.setFocusable(true);
            r.setOnClickListener(on);
        }
        return r;
    }

    public static Switch switchRow(Context c, String title, String sub, boolean checked, Consumer<Boolean> on) {
        Pal p = pal(c);
        Switch s = new Switch(c);
        CharSequence label = title;
        if (sub != null && !sub.isEmpty()) {
            android.text.SpannableStringBuilder sb = new android.text.SpannableStringBuilder(title + "\n" + sub);
            sb.setSpan(new android.text.style.StyleSpan(Typeface.BOLD), 0, title.length(), 0);
            sb.setSpan(new android.text.style.ForegroundColorSpan(p.muted), title.length() + 1, sb.length(), 0);
            sb.setSpan(new android.text.style.RelativeSizeSpan(0.85f), title.length() + 1, sb.length(), 0);
            label = sb;
        } else {
            android.text.SpannableStringBuilder sb = new android.text.SpannableStringBuilder(title);
            sb.setSpan(new android.text.style.StyleSpan(Typeface.BOLD), 0, title.length(), 0);
            label = sb;
        }
        s.setText(label);
        s.setTextSize(15.5f);
        s.setTextColor(p.text);
        s.setTypeface(body(c));
        s.setLineSpacing(0, 1.15f);
        s.setChecked(checked);
        s.setSwitchPadding(dp(c, 16));
        s.setPadding(dp(c, 2), dp(c, 10), dp(c, 2), dp(c, 10));
        int[][] st = {new int[]{android.R.attr.state_checked}, new int[0]};
        s.setThumbTintList(new ColorStateList(st, new int[]{p.accent, p.dark ? 0xFF9AA59F : 0xFFFFFFFF}));
        s.setTrackTintList(new ColorStateList(st, new int[]{(p.accent & 0x00FFFFFF) | 0x77000000, p.dark ? 0xFF3A4843 : 0xFFC9C4B6}));
        s.setOnCheckedChangeListener((b, v) -> on.accept(v));
        return s;
    }

    /** Kontrol pilihan bersegmen. */
    public static LinearLayout segmented(Context c, String[] opts, int sel, IntConsumer on) {
        Pal p = pal(c);
        LinearLayout box = hbox(c);
        box.setBackground(round(p.surface2, 14, c));
        int pad = dp(c, 3);
        box.setPadding(pad, pad, pad, pad);
        TextView[] items = new TextView[opts.length];
        final int[] cur = {sel};
        Runnable paint = () -> {
            for (int i = 0; i < items.length; i++) {
                boolean on2 = i == cur[0];
                items[i].setTextColor(on2 ? p.onAccent : p.text2);
                items[i].setTypeface(body(c), on2 ? Typeface.BOLD : Typeface.NORMAL);
                items[i].setBackground(on2 ? round(p.accent, 11, c) : null);
                items[i].setSelected(on2);
                items[i].setContentDescription(opts[i] + (on2 ? ", dipilih" : ""));
            }
        };
        for (int i = 0; i < opts.length; i++) {
            final int idx = i;
            TextView t = text(c, opts[i], 13.5f, p.text2, false);
            t.setGravity(Gravity.CENTER);
            t.setPadding(dp(c, 4), dp(c, 9), dp(c, 4), dp(c, 9));
            t.setMaxLines(2);
            t.setOnClickListener(v -> { cur[0] = idx; paint.run(); on.accept(idx); });
            items[i] = t;
            box.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
        }
        paint.run();
        return box;
    }

    /** Daftar pilihan bertanda radio, cocok untuk opsi berteks panjang. */
    public static LinearLayout choices(Context c, String[] opts, Typeface[] faces, int sel, IntConsumer on) {
        Pal p = pal(c);
        LinearLayout box = vbox(c);
        TextView[] items = new TextView[opts.length];
        final int[] cur = {sel};
        Runnable paint = () -> {
            for (int i = 0; i < items.length; i++) {
                boolean on2 = i == cur[0];
                items[i].setText((on2 ? "◉  " : "○  ") + opts[i]);
                items[i].setTextColor(on2 ? p.text : p.text2);
                items[i].setContentDescription(opts[i] + (on2 ? ", dipilih" : ""));
            }
        };
        for (int i = 0; i < opts.length; i++) {
            final int idx = i;
            TextView t = text(c, opts[i], 15, p.text2, false);
            if (faces != null && faces[i] != null) t.setTypeface(faces[i]);
            t.setPadding(dp(c, 2), dp(c, 10), dp(c, 2), dp(c, 10));
            t.setBackground(ripple(c, round(0, 10, c), 10));
            t.setOnClickListener(v -> { cur[0] = idx; paint.run(); on.accept(idx); });
            items[i] = t;
            box.addView(t);
        }
        paint.run();
        return box;
    }

    /** Penggeser dengan label nilai yang diperbarui. */
    public static LinearLayout slider(Context c, String label, int min, int max, int val,
                                      java.util.function.IntFunction<String> fmt, IntConsumer on, Runnable onStop) {
        Pal p = pal(c);
        LinearLayout box = vbox(c);
        LinearLayout head = hbox(c);
        TextView l = text(c, label, 15.5f, p.text, true);
        TextView v = text(c, fmt.apply(val), 14, p.accent, true);
        head.addView(l, weight(1, 0, c));
        head.addView(v);
        box.addView(head);
        SeekBar s = new SeekBar(c);
        s.setMax(max - min);
        s.setProgress(val - min);
        s.setProgressTintList(ColorStateList.valueOf(p.accent));
        s.setThumbTintList(ColorStateList.valueOf(p.accent));
        s.setProgressBackgroundTintList(ColorStateList.valueOf(p.line));
        s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int pr, boolean user) {
                v.setText(fmt.apply(pr + min));
                if (user) on.accept(pr + min);
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) { if (onStop != null) onStop.run(); }
        });
        box.addView(s, lp(c, 4));
        return box;
    }

    public static EditText search(Context c, String hint) {
        Pal p = pal(c);
        EditText e = new EditText(c);
        e.setHint(hint);
        e.setSingleLine(true);
        e.setInputType(InputType.TYPE_CLASS_TEXT);
        e.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        e.setTextColor(p.text);
        e.setHintTextColor(p.muted);
        e.setTextSize(15);
        e.setTypeface(body(c));
        e.setBackground(outline(p.surface, p.line, 24, c));
        e.setPadding(dp(c, 18), dp(c, 12), dp(c, 48), dp(c, 12));
        e.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_search, 0, 0, 0);
        e.setCompoundDrawablePadding(dp(c, 10));
        e.setCompoundDrawableTintList(ColorStateList.valueOf(p.muted));
        e.setOnEditorActionListener((v, id, ev) -> { hideKeyboard(v); return true; });
        return e;
    }

    /** Kolom cari dengan tombol hapus (x) yang muncul saat ada teks. */
    public static FrameLayout searchBox(Context c, EditText e) {
        Pal p = pal(c);
        FrameLayout f = new FrameLayout(c);
        f.addView(e, new FrameLayout.LayoutParams(-1, -2));
        android.widget.ImageView x = new android.widget.ImageView(c);
        x.setImageResource(R.drawable.ic_close);
        x.setImageTintList(ColorStateList.valueOf(p.muted));
        int pad = dp(c, 12);
        x.setPadding(pad, pad, pad, pad);
        x.setBackground(ripple(c, round(0, 22, c), 22));
        x.setContentDescription("Hapus pencarian");
        x.setVisibility(View.GONE);
        x.setOnClickListener(v -> { e.setText(""); hideKeyboard(e); });
        f.addView(x, frame(dp(c, 46), dp(c, 46), Gravity.END | Gravity.CENTER_VERTICAL));
        e.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int d) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int d) {}
            @Override public void afterTextChanged(android.text.Editable s) { x.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE); }
        });
        return f;
    }

    public static void hideKeyboard(View v) {
        android.view.inputmethod.InputMethodManager im = (android.view.inputmethod.InputMethodManager)
                v.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (im != null) im.hideSoftInputFromWindow(v.getWindowToken(), 0);
        v.clearFocus();
    }

    /** Bilah tombol tetap di bawah layar Ui.page (tidak ikut tergulir). */
    public static LinearLayout bottomBar(Activity a, LinearLayout pageContent) {
        Pal p = pal(a);
        LinearLayout root = (LinearLayout) pageContent.getParent().getParent();
        View line = new View(a);
        line.setBackgroundColor(p.line);
        root.addView(line, new LinearLayout.LayoutParams(-1, Math.max(1, dp(a, 0.6f))));
        LinearLayout bar = hbox(a);
        bar.setBackgroundColor(p.surface);
        bar.setPadding(dp(a, 18), dp(a, 10), dp(a, 18), dp(a, 12));
        root.addView(bar);
        return bar;
    }

    public static HorizontalScrollView chipRow(Context c, LinearLayout inner) {
        HorizontalScrollView h = new HorizontalScrollView(c);
        h.setHorizontalScrollBarEnabled(false);
        h.addView(inner);
        return h;
    }

    /**
     * Kerangka layar: bilah atas dengan tombol kembali dan judul, isi bergulir.
     * Mengembalikan wadah isi.
     */
    public static LinearLayout page(Activity a, String title) {
        Pal p = pal(a);
        LinearLayout root = vbox(a);
        root.setBackgroundColor(p.bg);
        LinearLayout bar = hbox(a);
        bar.setPadding(dp(a, 8), dp(a, 10), dp(a, 16), dp(a, 6));
        android.widget.ImageView back = new android.widget.ImageView(a);
        back.setImageResource(R.drawable.ic_back);
        back.setImageTintList(ColorStateList.valueOf(p.text));
        int pad = dp(a, 12);
        back.setPadding(pad, pad, pad, pad);
        back.setBackground(ripple(a, round(0, 24, a), 24));
        back.setContentDescription("Kembali");
        back.setOnClickListener(v -> a.finish());
        bar.addView(back, new LinearLayout.LayoutParams(dp(a, 48), dp(a, 48)));
        TextView t = title(a, title, 21);
        t.setMaxLines(1);
        t.setEllipsize(TextUtils.TruncateAt.END);
        bar.addView(t, weight(1, 4, a));
        root.addView(bar);
        ScrollView sv = new ScrollView(a);
        sv.setFillViewport(true);
        sv.setClipToPadding(false);
        LinearLayout content = vbox(a);
        content.setPadding(dp(a, 18), dp(a, 4), dp(a, 18), dp(a, 32));
        sv.addView(content);
        root.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1));
        a.setContentView(root);
        return content;
    }

    public static FrameLayout.LayoutParams frame(int w, int h, int gravity) {
        return new FrameLayout.LayoutParams(w, h, gravity);
    }

    public static void toast(Context c, String s) { Toast.makeText(c, s, Toast.LENGTH_SHORT).show(); }
    public static void toastLong(Context c, String s) { Toast.makeText(c, s, Toast.LENGTH_LONG).show(); }

    public static void removeFromParent(View v) {
        if (v.getParent() instanceof ViewGroup) ((ViewGroup) v.getParent()).removeView(v);
    }

    /** Dialog dengan warna tema aplikasi. */
    public static android.app.AlertDialog.Builder dialog(Context c) {
        return new android.app.AlertDialog.Builder(c, isDark(c)
                ? android.R.style.Theme_Material_Dialog_Alert : android.R.style.Theme_Material_Light_Dialog_Alert);
    }

    public static String hhmm(int h) { return String.format(java.util.Locale.ROOT, "%02d:00", h); }
}
