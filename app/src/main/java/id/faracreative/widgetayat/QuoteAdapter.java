package id.faracreative.widgetayat;

import android.content.Context;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Daftar kutipan berbentuk kartu (Pustaka, Favorit, Disembunyikan, Riwayat). */
final class QuoteAdapter extends BaseAdapter {
    private final Context c;
    private List<Quotes.Quote> items = new ArrayList<>();
    private Set<String> favs;

    QuoteAdapter(Context c) {
        this.c = c;
        favs = Prefs.set(c, "favs");
    }

    void set(List<Quotes.Quote> list) {
        items = list;
        favs = Prefs.set(c, "favs");
        notifyDataSetChanged();
    }

    @Override public int getCount() { return items.size(); }
    @Override public Quotes.Quote getItem(int i) { return items.get(i); }
    @Override public long getItemId(int i) { return items.get(i).index; }

    private static final class Holder { TextView tag, text, src; }

    @Override
    public View getView(int pos, View v, ViewGroup parent) {
        Holder h;
        if (v == null) {
            Ui.Pal p = Ui.pal(c);
            LinearLayout outer = Ui.vbox(c);
            outer.setPadding(Ui.dp(c, 18), Ui.dp(c, 5), Ui.dp(c, 18), Ui.dp(c, 5));
            LinearLayout card = Ui.card(c);
            card.setBackground(Ui.ripple(c, Ui.outline(p.surface, p.line, 18, c), 18));
            h = new Holder();
            h.tag = Ui.text(c, "", 11, p.accent, true);
            h.tag.setLetterSpacing(0.12f);
            h.text = Ui.text(c, "", 15.5f, p.text, false);
            h.text.setTypeface(Ui.display(c));
            h.text.setMaxLines(4);
            h.text.setEllipsize(TextUtils.TruncateAt.END);
            h.src = Ui.text(c, "", 12.5f, p.muted, true);
            h.src.setMaxLines(1);
            h.src.setEllipsize(TextUtils.TruncateAt.END);
            card.addView(h.tag);
            card.addView(h.text, Ui.lp(c, 6));
            card.addView(h.src, Ui.lp(c, 8));
            card.setDuplicateParentStateEnabled(true);
            outer.addView(card);
            outer.setTag(h);
            v = outer;
        } else {
            h = (Holder) v.getTag();
        }
        Quotes.Quote q = items.get(pos);
        h.tag.setText((favs.contains(q.key()) ? "♥  " : "") + q.header().toUpperCase(Locale.ROOT));
        h.text.setText(q.text);
        h.src.setText(q.source);
        return v;
    }
}
