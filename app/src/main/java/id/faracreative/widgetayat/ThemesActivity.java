package id.faracreative.widgetayat;

import android.app.Activity;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.Switch;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Matikan tema yang tidak ingin ditampilkan. */
public class ThemesActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        Ui.theme(this);
        super.onCreate(b);
        build();
    }

    private void build() {
        LinearLayout c = Ui.page(this, "Tema kutipan");
        c.addView(Ui.caption(this, "Matikan tema yang tidak ingin ditampilkan. Angka = jumlah kutipan. Tema bernama sama di ayat dan hadis ikut berubah bersama."));
        LinearLayout btns = Ui.hbox(this);
        btns.addView(Ui.button(this, "Aktifkan semua", 1, v -> { setAll(false); }), Ui.weight(1, 0, this));
        btns.addView(Ui.button(this, "Matikan semua", 1, v -> { setAll(true); }), Ui.weight(1, 10, this));
        c.addView(btns, Ui.lp(this, 12));
        section(c, "Ayat", QuoteData.tagCounts(Store.all(this), Quotes.KIND_AYAT));
        section(c, "Hadis", QuoteData.tagCounts(Store.all(this), Quotes.KIND_HADIS));
    }

    private void section(LinearLayout c, String title, LinkedHashMap<String, Integer> counts) {
        c.addView(Ui.section(this, title + " · " + counts.size() + " tema"));
        LinearLayout card = Ui.card(this);
        HashSet<String> blocked = Prefs.set(this, "blocked_tags");
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            String tag = e.getKey();
            Switch s = Ui.switchRow(this, tag + "  (" + e.getValue() + ")", null, !blocked.contains(tag), on -> {
                HashSet<String> bl = Prefs.set(this, "blocked_tags");
                if (on) bl.remove(tag); else bl.add(tag);
                Prefs.p(this).edit().putStringSet("blocked_tags", bl).apply();
            });
            card.addView(s);
        }
        c.addView(card);
    }

    private void setAll(boolean block) {
        HashSet<String> bl = new HashSet<>();
        if (block) {
            List<Quotes.Quote> all = Store.all(this);
            for (Quotes.Quote q : all) bl.add(q.tag);
        }
        Prefs.p(this).edit().putStringSet("blocked_tags", bl).apply();
        if (block) Ui.toastLong(this, "Semua tema dimatikan. Bila tidak ada tema aktif, widget tetap menampilkan kutipan dari semua tema.");
        recreate();
    }
}
