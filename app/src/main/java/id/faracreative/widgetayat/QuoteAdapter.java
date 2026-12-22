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
    private final java.util.function.Consumer<Quotes.Quote> onMore;

    QuoteAdapter(Context c, java.util.function.Consumer<Quotes.Quote> onMore) {
        this.c = c;
        this.onMore = onMore;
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

    private static final class Holder { TextView tag, text, src; android.widget.ImageView more; }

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
            h.more = new android.widget.ImageView(c);
            h.more.setImageResource(R.drawable.ic_more);
            h.more.setImageTintList(android.content.res.ColorStateList.valueOf(p.muted));
            int mp = Ui.dp(c, 8);
            h.more.setPadding(mp, mp, mp, mp);
            h.more.setBackground(Ui.ripple(c, Ui.round(0, 20, c), 20));
            h.more.setFocusable(false);
            h.more.setContentDescription("Menu kutipan");
            LinearLayout top = Ui.hbox(c);
            top.addView(h.tag, Ui.weight(1, 0, c));
            top.addView(h.more, new LinearLayout.LayoutParams(Ui.dp(c, 40), Ui.dp(c, 40)));
            card.setPadding(card.getPaddingLeft(), Ui.dp(c, 6), Ui.dp(c, 6), card.getPaddingBottom());
            h.text.setPadding(0, 0, Ui.dp(c, 10), 0);
            card.addView(top);
            card.addView(h.text, Ui.lp(c, 0));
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
        h.more.setOnClickListener(x -> { if (onMore != null) onMore.accept(q); });
        return v;
    }
}
