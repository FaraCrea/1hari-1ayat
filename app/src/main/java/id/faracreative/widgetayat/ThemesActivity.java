package id.faracreative.widgetayat;

import android.app.Activity;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Pilih tema yang boleh tampil, dikelompokkan menjadi Ayat dan Hadis (urut abjad, dengan jumlah).
 * Tema yang dimatikan tidak pernah dipilih untuk widget, layar penuh, atau notifikasi.
 */
public class ThemesActivity extends Activity {
    private final Set<String> blocked = new HashSet<>();
    private final List<Switch> switches = new ArrayList<>();
    private final List<String> tags = new ArrayList<>();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Ui.BG);
        getWindow().setNavigationBarColor(Ui.BG);
        blocked.addAll(Settings.blockedTags(this));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(Ui.dp(this, 18), Ui.dp(this, 28), Ui.dp(this, 18), Ui.dp(this, 24));
        root.addView(Ui.text(this, "Tema kutipan", 24, Ui.TEXT, true));
        root.addView(Ui.text(this, "Matikan tema yang tidak ingin ditampilkan. Angka = jumlah kutipan. Tema bernama "
                + "sama di ayat dan hadis ikut berubah bersama.", 13, Ui.MUTED, false), Ui.lp(this, 4));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        l1.rightMargin = Ui.dp(this, 6);
        row.addView(Ui.button(this, "Aktifkan semua", false, v -> setAll(true)), l1);
        LinearLayout.LayoutParams l2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        l2.leftMargin = Ui.dp(this, 6);
        row.addView(Ui.button(this, "Matikan semua", false, v -> setAll(false)), l2);
        root.addView(row, Ui.lp(this, 14));

        Map<String, int[]> counts = new TreeMap<>(QuoteManager.tagCounts(this));
        for (int kind = 0; kind < 2; kind++) {
            LinearLayout card = Ui.card(this);
            int total = 0;
            for (Map.Entry<String, int[]> e : counts.entrySet()) {
                int n = e.getValue()[kind];
                if (n == 0) continue;
                total += n;
                String tag = e.getKey();
                Switch s = Ui.switchRow(this, tag + "  (" + n + ")", !blocked.contains(tag), on -> {
                    if (on) blocked.remove(tag);
                    else blocked.add(tag);
                    Settings.setBlockedTags(this, new HashSet<>(blocked));
                    syncAll();
                });
                s.setTextSize(14);
                switches.add(s);
                tags.add(tag);
                card.addView(s);
            }
            root.addView(Ui.section(this, (kind == 0 ? "Ayat" : "Hadis") + " · " + total), Ui.lp(this, 18));
            root.addView(card);
        }

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(Ui.BG);
        sv.addView(root, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(sv);
    }

    /** Samakan semua sakelar bernama sama (tema yang ada di ayat dan hadis). */
    private void syncAll() {
        for (int i = 0; i < switches.size(); i++) switches.get(i).setChecked(!blocked.contains(tags.get(i)));
    }

    private void setAll(boolean on) {
        blocked.clear();
        if (!on) blocked.addAll(tags);
        Settings.setBlockedTags(this, new HashSet<>(blocked));
        syncAll();
    }
}
