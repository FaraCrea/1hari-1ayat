package id.faracreative.widgetayat;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Locale;

/** Layar penuh satu kutipan: Arab, Latin, terjemah, sumber, renungan, penjelasan, dan dasar verifikasi. */
public class QuoteActivity extends Activity {
    private Quotes.Quote quote;
    private LinearLayout content;
    private ScrollView scroll;
    private LinearLayout actions;
    private boolean quiet;
    private Ui.Pal p;

    @Override
    protected void onCreate(Bundle b) {
        Ui.theme(this);
        super.onCreate(b);
        p = Ui.pal(this);
        quiet = Engine.quietNow(this);
        load(getIntent());
        if (quote == null) { finish(); return; }
        Prefs.markActiveDay(this);
        build();
    }

    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        load(i);
        if (quote != null) fill();
    }

    private void load(Intent i) {
        int idx = i.getIntExtra("index", -1);
        quote = idx >= 0 ? Store.get(this, idx) : Engine.current(this);
    }

    private int bg() { return quiet ? (p.dark ? 0xFF080C0B : 0xFFE9E4D8) : p.bg; }
    private int fg() { return quiet ? (p.dark ? 0xFFBFB8A8 : 0xFF3B4540) : p.text; }

    private void build() {
        LinearLayout root = Ui.vbox(this);
        root.setBackgroundColor(bg());
        getWindow().setStatusBarColor(bg());
        getWindow().setNavigationBarColor(bg());
        if (quiet) {
            android.view.WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.screenBrightness = 0.15f;
            getWindow().setAttributes(lp);
        }

        LinearLayout bar = Ui.hbox(this);
        bar.setPadding(Ui.dp(this, 8), Ui.dp(this, 8), Ui.dp(this, 8), Ui.dp(this, 4));
        bar.addView(icon(R.drawable.ic_back, "Tutup", v -> finish()));
        View sp = new View(this);
        bar.addView(sp, new LinearLayout.LayoutParams(0, 1, 1));
        bar.addView(textBtn("A−", v -> size(-1)));
        bar.addView(textBtn("A+", v -> size(1)));
        bar.addView(icon(R.drawable.ic_settings, "Pengaturan", v ->
                startActivity(new Intent(this, MainActivity.class).putExtra("tab", 3).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP))));
        root.addView(bar);

        scroll = new ScrollView(this);
        content = Ui.vbox(this);
        content.setPadding(Ui.dp(this, 20), Ui.dp(this, 4), Ui.dp(this, 20), Ui.dp(this, 24));
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        actions = Ui.hbox(this);
        actions.setPadding(Ui.dp(this, 6), Ui.dp(this, 4), Ui.dp(this, 6), Ui.dp(this, 10));
        actions.setBackgroundColor(bg());
        root.addView(actions);
        setContentView(root);
        fill();
    }

    private ImageView icon(int res, String desc, View.OnClickListener on) {
        ImageView iv = new ImageView(this);
        iv.setImageResource(res);
        iv.setImageTintList(ColorStateList.valueOf(fg()));
        int pad = Ui.dp(this, 12);
        iv.setPadding(pad, pad, pad, pad);
        iv.setBackground(Ui.ripple(this, Ui.round(0, 24, this), 24));
        iv.setContentDescription(desc);
        iv.setOnClickListener(on);
        iv.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48)));
        return iv;
    }

    private TextView textBtn(String s, View.OnClickListener on) {
        TextView t = Ui.text(this, s, 16, fg(), true);
        t.setGravity(Gravity.CENTER);
        t.setBackground(Ui.ripple(this, Ui.round(0, 24, this), 24));
        t.setOnClickListener(on);
        t.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48)));
        t.setContentDescription(s.equals("A+") ? "Perbesar teks" : "Perkecil teks");
        return t;
    }

    private void size(int d) {
        int v = Math.max(-3, Math.min(8, Prefs.i(this, "reader_size", 0) + d));
        Prefs.put(this, "reader_size", v);
        fill();
    }

    private LinearLayout card() {
        LinearLayout c = Ui.vbox(this);
        int surf = quiet ? (p.dark ? 0xFF0F1513 : 0xFFF1ECE1) : p.surface;
        c.setBackground(Ui.outline(surf, quiet ? surf : p.line, 20, this));
        c.setPadding(Ui.dp(this, 20), Ui.dp(this, 16), Ui.dp(this, 20), Ui.dp(this, 18));
        return c;
    }

    private TextView label(String s) {
        TextView t = Ui.text(this, s, 11.5f, quiet ? p.muted : p.accent, true);
        t.setLetterSpacing(0.14f);
        return t;
    }

    private void fill() {
        content.removeAllViews();
        Quotes.Quote q = quote;
        int rs = Prefs.i(this, "reader_size", 0);

        TextView tag = label(q.header().toUpperCase(Locale.ROOT));
        tag.setBackground(Ui.round(quiet ? 0x14FFFFFF : p.soft, 14, this));
        tag.setPadding(Ui.dp(this, 12), Ui.dp(this, 6), Ui.dp(this, 12), Ui.dp(this, 6));
        LinearLayout tagRow = Ui.hbox(this);
        tagRow.addView(tag);
        content.addView(tagRow);

        if (!q.arab.isEmpty()) {
            LinearLayout c = card();
            TextView ar = Ui.text(this, q.arab, 26 + rs * 1.5f, fg(), false);
            ar.setTypeface(Ui.arab(this));
            ar.setTextDirection(View.TEXT_DIRECTION_RTL);
            ar.setGravity(Gravity.CENTER);
            ar.setLineSpacing(0, 1.6f);
            ar.setTextIsSelectable(true);
            c.addView(ar);
            if (!q.latin.isEmpty() && Prefs.b(this, "latin", true)) {
                TextView la = Ui.text(this, q.latin, 14.5f + rs * 0.5f, p.muted, false);
                la.setTypeface(Ui.body(this), Typeface.ITALIC);
                la.setGravity(Gravity.CENTER);
                la.setTextIsSelectable(true);
                c.addView(la, Ui.lp(this, 14));
            }
            content.addView(c, Ui.lp(this, 14));
        }

        LinearLayout t = card();
        t.addView(label("TERJEMAH"));
        TextView tx = Ui.text(this, q.text, 19 + rs, fg(), false);
        tx.setTypeface(Ui.display(this));
        tx.setLineSpacing(0, 1.42f);
        tx.setTextIsSelectable(true);
        t.addView(tx, Ui.lp(this, 10));
        TextView src = Ui.text(this, "— " + q.source, 14, quiet ? p.muted : p.accent, true);
        src.setTextIsSelectable(true);
        t.addView(src, Ui.lp(this, 14));
        content.addView(t, Ui.lp(this, 12));

        if (!q.renungan.isEmpty()) {
            LinearLayout r = card();
            r.addView(label("RENUNGAN"));
            r.addView(Ui.caption(this, "Catatan penulis, bukan bagian dalil."), Ui.lp(this, 2));
            TextView rv = Ui.text(this, q.renungan, 15.5f + rs * 0.7f, quiet ? fg() : p.text2, false);
            rv.setLineSpacing(0, 1.35f);
            rv.setTextIsSelectable(true);
            r.addView(rv, Ui.lp(this, 8));
            content.addView(r, Ui.lp(this, 12));
        }
        if (!q.expl.isEmpty()) {
            LinearLayout e = card();
            e.addView(label("PENJELASAN"));
            TextView ev = Ui.text(this, q.expl, 15.5f + rs * 0.7f, quiet ? fg() : p.text2, false);
            ev.setLineSpacing(0, 1.35f);
            ev.setTextIsSelectable(true);
            e.addView(ev, Ui.lp(this, 8));
            content.addView(e, Ui.lp(this, 12));
        }
        if (!q.basis.isEmpty()) {
            LinearLayout d = card();
            d.addView(label("DASAR"));
            TextView dv = Ui.text(this, q.basis, 13.5f, p.muted, false);
            dv.setTextIsSelectable(true);
            d.addView(dv, Ui.lp(this, 8));
            content.addView(d, Ui.lp(this, 12));
        }
        if (Actions.isHidden(this, q)) {
            TextView h = Ui.caption(this, "Kutipan ini sedang disembunyikan dan tidak muncul di widget.");
            h.setGravity(Gravity.CENTER);
            content.addView(h, Ui.lp(this, 14));
        }
        scroll.scrollTo(0, 0);
        buildActions();
    }

    private void buildActions() {
        actions.removeAllViews();
        Quotes.Quote q = quote;
        boolean fav = Actions.isFav(this, q);
        boolean hidden = Actions.isHidden(this, q);
        add(fav ? R.drawable.ic_heart_fill : R.drawable.ic_heart, fav ? "Favorit ✓" : "Favorit", v -> { Actions.toggleFav(this, q); buildActions(); });
        add(R.drawable.ic_share, "Bagikan", v -> Actions.share(this, q));
        add(R.drawable.ic_copy, "Salin", v -> Actions.copy(this, q));
        add(hidden ? R.drawable.ic_eye : R.drawable.ic_eye_off, hidden ? "Tampilkan" : "Sembunyikan", v -> { Actions.toggleHidden(this, q); fill(); });
        if (q.index != Prefs.i(this, "last_index", -1)) {
            add(R.drawable.ic_widget, "Ke widget", v -> { Engine.show(this, q, true); Ui.toast(this, "Dipasang di widget"); buildActions(); });
        } else {
            add(R.drawable.ic_next, "Berikutnya", v -> {
                Quotes.Quote n = Engine.change(this);
                if (n != null) { quote = n; fill(); }
            });
        }
    }

    private void add(int icon, String label, View.OnClickListener on) {
        LinearLayout a = Ui.action(this, icon, label, on);
        actions.addView(a, new LinearLayout.LayoutParams(0, -2, 1));
    }
}
