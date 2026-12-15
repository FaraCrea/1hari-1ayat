package id.faracreative.widgetayat;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Dua daftar: Favorit (ketuk untuk membuka layar penuh, "Hapus" untuk mencabut) dan Disembunyikan
 * ("Tampilkan lagi" mengembalikan kutipan ke putaran).
 */
public class FavoritesActivity extends Activity {
    private LinearLayout list;
    private int tab; // 0 favorit, 1 disembunyikan

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Ui.BG);
        getWindow().setNavigationBarColor(Ui.BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(Ui.dp(this, 18), Ui.dp(this, 28), Ui.dp(this, 18), Ui.dp(this, 24));
        root.addView(Ui.text(this, "Favorit & Disembunyikan", 24, Ui.TEXT, true));
        root.addView(Ui.segmented(this, new String[]{"Favorit", "Disembunyikan"}, 0, i -> {
            tab = i;
            render();
        }), Ui.lp(this, 16));
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        root.addView(list, Ui.lp(this, 8));
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(Ui.BG);
        sv.addView(root, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(sv);
    }

    @Override
    protected void onResume() {
        super.onResume();
        render();
    }

    private void render() {
        list.removeAllViews();
        Set<String> keys = tab == 0 ? Settings.favs(this) : Settings.hidden(this);
        List<Quotes.Quote> items = QuoteManager.byKeys(this, keys);
        if (items.isEmpty()) {
            list.addView(Ui.text(this, tab == 0
                    ? "Belum ada favorit. Buka layar penuh sebuah kutipan lalu ketuk ♡ Favorit."
                    : "Tidak ada kutipan yang disembunyikan. Di layar penuh, ketuk Sembunyikan untuk menyingkirkan "
                    + "kutipan yang tidak kamu inginkan.", 14, Ui.MUTED, false), Ui.lp(this, 12));
            return;
        }
        for (Quotes.Quote q : items) {
            LinearLayout card = Ui.card(this);
            card.addView(Ui.text(this, q.header().toUpperCase(Locale.ROOT), 11, Ui.GOLD, true));
            String snippet = q.text.length() > 220 ? q.text.substring(0, 220).trim() + "…" : q.text;
            TextView body = Ui.text(this, snippet, 15, Ui.TEXT, false);
            body.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 8));
            card.addView(body);
            card.addView(Ui.text(this, q.source, 12, Ui.MUTED, false));
            TextView act = Ui.text(this, tab == 0 ? "Hapus dari favorit" : "Tampilkan lagi", 12, Ui.GOLD, true);
            act.setPadding(0, Ui.dp(this, 10), 0, 0);
            act.setOnClickListener(v -> {
                if (tab == 0) Settings.toggleFav(this, q.key());
                else Settings.toggleHidden(this, q.key());
                render();
            });
            card.addView(act);
            card.setOnClickListener(v -> startActivity(new Intent(this, QuoteActivity.class)
                    .putExtra(QuoteActivity.EXTRA_INDEX, q.index)));
            list.addView(card, Ui.lp(this, 12));
        }
    }
}
