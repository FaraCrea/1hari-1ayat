package id.faracreative.widgetayat;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Layar utama dengan empat tab: Beranda, Pustaka, Koleksi, Atur. */
public class MainActivity extends Activity {
    static final int TAB_HOME = 0, TAB_LIBRARY = 1, TAB_SAVED = 2, TAB_SETTINGS = 3;
    static final int[] QUIET_START = {20, 21, 22, 23, 0};
    static final int[] QUIET_END = {3, 4, 5, 6};
    static final int[] DAILY_HOURS = {5, 6, 7, 12, 18, 19, 20, 21};
    private static final int REQ_EXPORT = 11, REQ_IMPORT = 12, REQ_NOTIF = 13;

    private Ui.Pal p;
    private FrameLayout body;
    private LinearLayout nav;
    private int tab = TAB_HOME;
    private final View[] pages = new View[4];

    // Pustaka
    private QuoteAdapter libAdapter;
    private String libQuery = "";
    private int libKind = Quotes.KIND_MIX;
    private String libTag = null;
    private TextView libCount;
    private LinearLayout libTags;

    // Koleksi
    private QuoteAdapter savedAdapter;
    private int savedMode = 0;
    private TextView savedEmpty;

    @Override
    protected void onCreate(Bundle b) {
        Ui.theme(this);
        super.onCreate(b);
        p = Ui.pal(this);
        if (b != null) tab = b.getInt("tab", TAB_HOME);
        tab = getIntent().getIntExtra("tab", tab);

        LinearLayout root = Ui.vbox(this);
        root.setBackgroundColor(p.bg);
        body = new FrameLayout(this);
        root.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));
        View line = new View(this);
        line.setBackgroundColor(p.line);
        root.addView(line, new LinearLayout.LayoutParams(-1, Math.max(1, Ui.dp(this, 0.6f))));
        nav = Ui.hbox(this);
        nav.setBackgroundColor(p.surface);
        nav.setPadding(Ui.dp(this, 6), Ui.dp(this, 4), Ui.dp(this, 6), Ui.dp(this, 6));
        root.addView(nav);
        setContentView(root);
        getWindow().setNavigationBarColor(p.surface);

        Store.all(this);
        Engine.current(this);
        Engine.apply(this);

        if (!Prefs.b(this, "first_run_done", false)) {
            Prefs.put(this, "first_run_done", true);
            startActivity(new Intent(this, WelcomeActivity.class));
        }
        Updates.autoCheck(this, () -> { if (tab == TAB_HOME) show(TAB_HOME, true); });
        show(tab, true);
    }

    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        if (i.hasExtra("tab")) show(i.getIntExtra("tab", TAB_HOME), true);
    }

    @Override
    protected void onSaveInstanceState(Bundle o) {
        super.onSaveInstanceState(o);
        o.putInt("tab", tab);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Prefs.markActiveDay(this);
        if (tab == TAB_HOME || tab == TAB_SAVED) show(tab, true);
        else if (tab == TAB_LIBRARY && libAdapter != null) libAdapter.notifyDataSetChanged();
    }

    @Override
    public void onBackPressed() {
        if (tab != TAB_HOME) show(TAB_HOME, false);
        else super.onBackPressed();
    }

    // ---------------- Navigasi ----------------

    private void buildNav() {
        nav.removeAllViews();
        String[] names = {"Beranda", "Pustaka", "Koleksi", "Atur"};
        int[] icons = {R.drawable.ic_home, R.drawable.ic_book, R.drawable.ic_heart, R.drawable.ic_settings};
        for (int i = 0; i < 4; i++) {
            final int k = i;
            boolean on = i == tab;
            LinearLayout item = Ui.vbox(this);
            item.setGravity(Gravity.CENTER_HORIZONTAL);
            item.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 4));
            ImageView iv = new ImageView(this);
            iv.setImageResource(icons[i]);
            iv.setImageTintList(ColorStateList.valueOf(on ? p.accent : p.muted));
            int pad = Ui.dp(this, 4);
            iv.setPadding(Ui.dp(this, 18), pad, Ui.dp(this, 18), pad);
            if (on) iv.setBackground(Ui.round(p.soft, 16, this));
            item.addView(iv, new LinearLayout.LayoutParams(Ui.dp(this, 64), Ui.dp(this, 32)));
            TextView t = Ui.text(this, names[i], 12, on ? p.text : p.muted, on);
            t.setGravity(Gravity.CENTER);
            item.addView(t, Ui.lp(this, 3));
            item.setOnClickListener(v -> show(k, k == TAB_HOME || k == TAB_SAVED));
            item.setContentDescription(names[i]);
            nav.addView(item, new LinearLayout.LayoutParams(0, -2, 1));
        }
    }

    void show(int t, boolean rebuild) {
        tab = Math.max(0, Math.min(3, t));
        if (rebuild || pages[tab] == null) {
            switch (tab) {
                case TAB_HOME: pages[tab] = home(); break;
                case TAB_LIBRARY: pages[tab] = pages[tab] != null ? pages[tab] : library(); break;
                case TAB_SAVED: pages[tab] = saved(); break;
                default: pages[tab] = settings();
            }
        }
        body.removeAllViews();
        Ui.removeFromParent(pages[tab]);
        body.addView(pages[tab], new FrameLayout.LayoutParams(-1, -1));
        buildNav();
    }

    private ScrollView scrollPage(LinearLayout content) {
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        content.setPadding(Ui.dp(this, 18), Ui.dp(this, 18), Ui.dp(this, 18), Ui.dp(this, 28));
        sv.addView(content);
        return sv;
    }

    // ---------------- Beranda ----------------

    private View home() {
        LinearLayout c = Ui.vbox(this);
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        LocalDate today = LocalDate.now();
        int off = Prefs.hijriOffset(this);

        LinearLayout top = Ui.hbox(this);
        LinearLayout greet = Ui.vbox(this);
        greet.addView(Ui.caption(this, today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", new Locale("id", "ID")))
                + "  ·  " + Occasions.hijriText(today, off)));
        greet.addView(Ui.title(this, "Selamat " + Occasions.partOfDay(hour), 26), Ui.lp(this, 2));
        top.addView(greet, Ui.weight(1, 0, this));
        ImageView help = new ImageView(this);
        help.setImageResource(R.drawable.ic_help);
        help.setImageTintList(ColorStateList.valueOf(p.text2));
        int hp = Ui.dp(this, 10);
        help.setPadding(hp, hp, hp, hp);
        help.setBackground(Ui.ripple(this, Ui.round(p.surface2, 22, this), 22));
        help.setContentDescription("Cara pakai");
        help.setOnClickListener(v -> startActivity(new Intent(this, HelpActivity.class)));
        top.addView(help, new LinearLayout.LayoutParams(Ui.dp(this, 44), Ui.dp(this, 44)));
        c.addView(top);

        String occ = Occasions.name(today, off);
        if (occ != null && Prefs.timeAware(this)) {
            TextView chip = Ui.text(this, "✦  " + occ + " · kutipan bertema " + occ.toLowerCase(Locale.ROOT) + " diutamakan", 12.5f, p.accent, true);
            chip.setBackground(Ui.round(p.soft, 14, this));
            chip.setPadding(Ui.dp(this, 12), Ui.dp(this, 6), Ui.dp(this, 12), Ui.dp(this, 6));
            LinearLayout r = Ui.hbox(this);
            r.addView(chip);
            c.addView(r, Ui.lp(this, 12));
        }

        if (Updates.available != null) {
            Updater.Info info = Updates.available;
            LinearLayout up = Ui.card(this);
            up.addView(Ui.row(this, R.drawable.ic_download, "Pembaruan " + info.version + " tersedia", "Ketuk untuk melihat dan memperbarui", v -> Updates.showDialog(this, info)));
            c.addView(up, Ui.lp(this, 14));
        }

        c.addView(hero(Engine.current(this)), Ui.lp(this, 16));

        int widgets = Widgets.ids(this).length;
        LinearLayout ws = Ui.card(this);
        if (widgets == 0) {
            ws.addView(Ui.text(this, "Pasang widget di layar utama", 16, p.text, true));
            ws.addView(Ui.body(this, "Satu ayat atau hadis sahih menyapa setiap kali kamu membuka HP."), Ui.lp(this, 4));
            ws.addView(Ui.button(this, "Tambah widget", 0, v -> Widgets.requestPin(this)), Ui.lp(this, 12));
        } else {
            ws.addView(Ui.row(this, R.drawable.ic_widget, widgets + " widget aktif", "Berganti " + triggerText().toLowerCase(Locale.ROOT)
                    + (Engine.quietNow(this) ? " · mode tenang sedang aktif" : ""), v -> startActivity(new Intent(this, AppearanceActivity.class))));
        }
        c.addView(ws, Ui.lp(this, 14));

        boolean screenMode = Prefs.trigger(this) <= Prefs.TRIGGER_UNLOCK && Prefs.serviceOn(this);
        if (widgets > 0 && screenMode && !Actions.batteryFree(this)) {
            LinearLayout warn = Ui.card(this);
            warn.addView(Ui.row(this, R.drawable.ic_battery, "Agar widget tidak dimatikan sistem", "Set baterai aplikasi ke \"Tidak dibatasi\"", v -> Actions.batterySettings(this)));
            c.addView(warn, Ui.lp(this, 10));
        }

        LinearLayout stats = Ui.hbox(this);
        int total = Store.all(this).size();
        int seen = Math.min(total, Prefs.seen(this).size());
        stats.addView(stat(String.valueOf(Prefs.streak(this)), "hari beruntun"), Ui.weight(1, 0, this));
        stats.addView(stat(seen + "/" + total, "putaran ini"), Ui.weight(1, 10, this));
        stats.addView(stat(String.valueOf(Prefs.set(this, "favs").size()), "favorit"), Ui.weight(1, 10, this));
        c.addView(stats, Ui.lp(this, 14));

        List<String> hist = Prefs.history(this);
        if (hist.size() > 1) {
            c.addView(Ui.section(this, "Baru saja tampil"));
            LinearLayout hc = Ui.card(this);
            int n = 0;
            for (String k : hist) {
                Quotes.Quote q = Store.byKey(this, k);
                if (q == null || n >= 4) continue;
                if (n > 0) hc.addView(Ui.divider(this));
                TextView row = Ui.text(this, q.text, 14.5f, p.text2, false);
                row.setMaxLines(2);
                row.setEllipsize(TextUtils.TruncateAt.END);
                TextView src = Ui.text(this, q.source, 12, p.muted, true);
                LinearLayout col = Ui.vbox(this);
                col.addView(row);
                col.addView(src, Ui.lp(this, 3));
                col.setBackground(Ui.ripple(this, Ui.round(0, 10, this), 10));
                col.setOnClickListener(v -> Actions.open(this, q));
                hc.addView(col);
                n++;
            }
            TextView all = Ui.button(this, "Lihat semua riwayat", 2, v -> { savedMode = 1; show(TAB_SAVED, true); });
            hc.addView(all, Ui.lp(this, 6));
            c.addView(hc);
        }
        return scrollPage(c);
    }

    private View hero(Quotes.Quote q) {
        LinearLayout h = Ui.vbox(this);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                p.dark ? new int[]{0xFF173B30, 0xFF0F2620} : new int[]{0xFF1F6B52, 0xFF154A39});
        g.setCornerRadius(Ui.dp(this, 24));
        h.setBackground(Ui.ripple(this, g, 24));
        h.setPadding(Ui.dp(this, 22), Ui.dp(this, 20), Ui.dp(this, 22), Ui.dp(this, 12));
        if (q == null) {
            h.addView(Ui.text(this, "Data kutipan tidak terbaca.", 16, 0xFFF3EFE2, false));
            return h;
        }
        TextView tag = Ui.text(this, "DI WIDGET SEKARANG  ·  " + q.header().toUpperCase(Locale.ROOT), 11, 0xFFE9C77B, true);
        tag.setLetterSpacing(0.12f);
        tag.setMaxLines(1);
        tag.setEllipsize(TextUtils.TruncateAt.END);
        h.addView(tag);
        if (!q.arab.isEmpty() && q.arab.length() < 260) {
            TextView ar = Ui.text(this, q.arab, 21, 0xFFF3EFE2, false);
            ar.setTypeface(Ui.arab(this));
            ar.setTextDirection(View.TEXT_DIRECTION_RTL);
            ar.setGravity(Gravity.CENTER);
            ar.setLineSpacing(0, 1.5f);
            h.addView(ar, Ui.lp(this, 14));
        }
        TextView tx = Ui.text(this, q.text, 18, 0xFFF3EFE2, false);
        tx.setTypeface(Ui.display(this));
        tx.setLineSpacing(0, 1.38f);
        tx.setMaxLines(9);
        tx.setEllipsize(TextUtils.TruncateAt.END);
        h.addView(tx, Ui.lp(this, 12));
        TextView src = Ui.text(this, "— " + q.source, 13, 0xFFE9C77B, true);
        h.addView(src, Ui.lp(this, 12));
        LinearLayout act = Ui.hbox(this);
        act.addView(heroBtn(R.drawable.ic_next, "Ganti", v -> { Engine.change(this); show(TAB_HOME, true); }));
        boolean fav = Actions.isFav(this, q);
        act.addView(heroBtn(fav ? R.drawable.ic_heart_fill : R.drawable.ic_heart, fav ? "Favorit ✓" : "Favorit", v -> { Actions.toggleFav(this, q); show(TAB_HOME, true); }));
        act.addView(heroBtn(R.drawable.ic_share, "Bagikan", v -> Actions.share(this, q)));
        act.addView(heroBtn(R.drawable.ic_expand, "Buka", v -> Actions.open(this, q)));
        h.addView(act, Ui.lp(this, 10));
        h.setOnClickListener(v -> Actions.open(this, q));
        return h;
    }

    private View heroBtn(int icon, String label, View.OnClickListener on) {
        LinearLayout b = Ui.vbox(this);
        b.setGravity(Gravity.CENTER_HORIZONTAL);
        b.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 6));
        ImageView iv = new ImageView(this);
        iv.setImageResource(icon);
        iv.setImageTintList(ColorStateList.valueOf(0xFFF3EFE2));
        b.addView(iv, new LinearLayout.LayoutParams(Ui.dp(this, 22), Ui.dp(this, 22)));
        TextView t = Ui.text(this, label, 11.5f, 0xCCF3EFE2, false);
        t.setGravity(Gravity.CENTER);
        b.addView(t, Ui.lp(this, 4));
        b.setBackground(Ui.ripple(this, Ui.round(0, 12, this), 12));
        b.setOnClickListener(on);
        b.setContentDescription(label);
        b.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
        return b;
    }

    private LinearLayout stat(String big, String small) {
        LinearLayout s = Ui.card(this);
        s.setPadding(Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12));
        s.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView b = Ui.title(this, big, 20);
        b.setTextColor(p.accent);
        b.setMaxLines(1);
        s.addView(b);
        TextView t = Ui.caption(this, small);
        t.setGravity(Gravity.CENTER);
        t.setMaxLines(1);
        s.addView(t);
        return s;
    }

    private String triggerText() {
        switch (Prefs.trigger(this)) {
            case Prefs.TRIGGER_UNLOCK: return "Setiap HP dibuka kuncinya";
            case Prefs.TRIGGER_HOURS: return "Setiap " + Prefs.hours(this) + " jam";
            case Prefs.TRIGGER_DAILY: return "Setiap hari baru";
            default: return "Setiap layar menyala";
        }
    }

    // ---------------- Pustaka ----------------

    private View library() {
        ListView lv = list();
        LinearLayout head = Ui.vbox(this);
        head.setPadding(Ui.dp(this, 18), Ui.dp(this, 18), Ui.dp(this, 18), Ui.dp(this, 6));
        head.addView(Ui.title(this, "Pustaka", 26));
        head.addView(Ui.caption(this, "Semua ayat dan hadis di aplikasi, lengkap dengan sumbernya."), Ui.lp(this, 2));
        EditText search = Ui.search(this, "Cari kata, tema, atau sumber (mis. QS. Al-Baqarah)");
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) { libQuery = s.toString(); refreshLibrary(); }
        });
        head.addView(search, Ui.lp(this, 14));
        LinearLayout kinds = Ui.hbox(this);
        String[] kn = {"Semua", "Ayat", "Hadis"};
        TextView[] kc = new TextView[3];
        for (int i = 0; i < 3; i++) {
            final int k = i;
            kc[i] = Ui.chip(this, kn[i], i == libKind, v -> {
                libKind = k;
                libTag = null;
                for (int j = 0; j < 3; j++) Ui.styleChip(kc[j], j == k);
                buildTagChips();
                refreshLibrary();
            });
            kinds.addView(kc[i], Ui.wrap(this, i == 0 ? 0 : 8));
        }
        head.addView(kinds, Ui.lp(this, 12));
        libTags = Ui.hbox(this);
        head.addView(Ui.chipRow(this, libTags), Ui.lp(this, 10));
        libCount = Ui.caption(this, "");
        head.addView(libCount, Ui.lp(this, 10));
        lv.addHeaderView(head, null, false);
        libAdapter = new QuoteAdapter(this);
        lv.setAdapter(libAdapter);
        hookList(lv);
        buildTagChips();
        refreshLibrary();
        return lv;
    }

    private void buildTagChips() {
        libTags.removeAllViews();
        LinkedHashMap<String, Integer> counts = QuoteData.tagCounts(Store.all(this), libKind);
        List<TextView> chips = new ArrayList<>();
        List<String> keys = new ArrayList<>();
        keys.add(null);
        keys.addAll(counts.keySet());
        for (int i = 0; i < keys.size(); i++) {
            String tag = keys.get(i);
            String label = tag == null ? "Semua tema" : tag + " " + counts.get(tag);
            TextView ch = Ui.chip(this, label, tag == null ? libTag == null : tag.equals(libTag), null);
            ch.setOnClickListener(v -> {
                libTag = tag;
                for (int j = 0; j < chips.size(); j++) {
                    String t2 = keys.get(j);
                    Ui.styleChip(chips.get(j), t2 == null ? libTag == null : t2.equals(libTag));
                }
                refreshLibrary();
            });
            chips.add(ch);
            libTags.addView(ch, Ui.wrap(this, i == 0 ? 0 : 8));
        }
    }

    private void refreshLibrary() {
        List<Quotes.Quote> r = QuoteData.search(Store.all(this), libQuery, libKind, libTag);
        libAdapter.set(r);
        libCount.setText(r.size() + " kutipan");
    }

    private ListView list() {
        ListView lv = new ListView(this);
        lv.setDivider(null);
        lv.setDividerHeight(0);
        lv.setSelector(new android.graphics.drawable.ColorDrawable(0));
        lv.setClipToPadding(false);
        lv.setPadding(0, 0, 0, Ui.dp(this, 24));
        lv.setBackgroundColor(p.bg);
        return lv;
    }

    private void hookList(ListView lv) {
        lv.setOnItemClickListener((parent, v, pos, id) -> {
            Object o = parent.getItemAtPosition(pos);
            if (o instanceof Quotes.Quote) Actions.open(this, (Quotes.Quote) o);
        });
        lv.setOnItemLongClickListener((parent, v, pos, id) -> {
            Object o = parent.getItemAtPosition(pos);
            if (!(o instanceof Quotes.Quote)) return false;
            Quotes.Quote q = (Quotes.Quote) o;
            boolean fav = Actions.isFav(this, q), hid = Actions.isHidden(this, q);
            String[] items = {fav ? "Hapus dari favorit" : "♡ Simpan ke favorit", "Pasang di widget", "Bagikan", "Salin",
                    hid ? "Tampilkan lagi" : "Sembunyikan"};
            Ui.dialog(this).setTitle(q.source).setItems(items, (d, w) -> {
                switch (w) {
                    case 0: Actions.toggleFav(this, q); break;
                    case 1: Engine.show(this, q, true); Ui.toast(this, "Dipasang di widget"); break;
                    case 2: Actions.share(this, q); break;
                    case 3: Actions.copy(this, q); break;
                    default: Actions.toggleHidden(this, q);
                }
                if (tab == TAB_SAVED) refreshSaved();
                else if (libAdapter != null) libAdapter.set(QuoteData.search(Store.all(this), libQuery, libKind, libTag));
            }).show();
            return true;
        });
    }

    // ---------------- Koleksi ----------------

    private View saved() {
        ListView lv = list();
        LinearLayout head = Ui.vbox(this);
        head.setPadding(Ui.dp(this, 18), Ui.dp(this, 18), Ui.dp(this, 18), Ui.dp(this, 6));
        head.addView(Ui.title(this, "Koleksi", 26));
        head.addView(Ui.segmented(this, new String[]{"Favorit", "Riwayat", "Disembunyikan"}, savedMode, i -> { savedMode = i; refreshSaved(); }), Ui.lp(this, 14));
        savedEmpty = Ui.body(this, "");
        savedEmpty.setGravity(Gravity.CENTER);
        savedEmpty.setPadding(Ui.dp(this, 12), Ui.dp(this, 28), Ui.dp(this, 12), Ui.dp(this, 12));
        head.addView(savedEmpty);
        lv.addHeaderView(head, null, false);
        savedAdapter = new QuoteAdapter(this);
        lv.setAdapter(savedAdapter);
        hookList(lv);
        refreshSaved();
        return lv;
    }

    private void refreshSaved() {
        List<Quotes.Quote> out = new ArrayList<>();
        String empty;
        if (savedMode == 1) {
            for (String k : Prefs.history(this)) { Quotes.Quote q = Store.byKey(this, k); if (q != null) out.add(q); }
            empty = "Belum ada riwayat. Kutipan yang tampil di widget akan tercatat di sini.";
        } else {
            HashSet<String> set = Prefs.set(this, savedMode == 0 ? "favs" : "hidden");
            for (Quotes.Quote q : Store.all(this)) if (set.contains(q.key())) out.add(q);
            empty = savedMode == 0 ? "Belum ada favorit. Buka layar penuh sebuah kutipan lalu ketuk ♡ Favorit."
                    : "Tidak ada kutipan yang disembunyikan. Di layar penuh, ketuk Sembunyikan untuk menyingkirkan kutipan yang tidak kamu inginkan.";
        }
        savedAdapter.set(out);
        savedEmpty.setText(out.isEmpty() ? empty : out.size() + " kutipan" + (savedMode == 1 ? " terakhir" : ""));
        savedEmpty.setGravity(out.isEmpty() ? Gravity.CENTER : Gravity.START);
        savedEmpty.setPadding(Ui.dp(this, out.isEmpty() ? 12 : 2), Ui.dp(this, out.isEmpty() ? 28 : 12), Ui.dp(this, 12), Ui.dp(this, 4));
    }

    // ---------------- Atur ----------------

    private View settings() {
        LinearLayout c = Ui.vbox(this);
        c.addView(Ui.title(this, "Atur", 26));

        // Widget
        c.addView(Ui.section(this, "Widget"));
        LinearLayout w = Ui.card(this);
        w.addView(Ui.row(this, R.drawable.ic_widget, "Tambah widget ke layar utama", null, v -> Widgets.requestPin(this)));
        w.addView(Ui.row(this, R.drawable.ic_palette, "Tampilan widget", "Tema, huruf, ukuran, transparansi, dan aksi ketuk", v -> startActivity(new Intent(this, AppearanceActivity.class))));
        c.addView(w);

        // Pergantian
        c.addView(Ui.section(this, "Kapan kutipan berganti"));
        LinearLayout t = Ui.card(this);
        LinearLayout hoursBox = Ui.vbox(this), svcBox = Ui.vbox(this);
        t.addView(Ui.choices(this, new String[]{"Setiap layar menyala", "Setiap HP dibuka kuncinya", "Setiap beberapa jam", "Setiap hari baru"}, null,
                Prefs.trigger(this), i -> {
                    Prefs.put(this, "trigger", i);
                    hoursBox.setVisibility(i == Prefs.TRIGGER_HOURS ? View.VISIBLE : View.GONE);
                    svcBox.setVisibility(i <= Prefs.TRIGGER_UNLOCK ? View.VISIBLE : View.GONE);
                    Engine.apply(this);
                }));
        hoursBox.addView(Ui.segmented(this, new String[]{"1 jam", "3 jam", "6 jam", "12 jam"}, Prefs.hoursIndex(this), i -> { Prefs.put(this, "hours_idx", i); Engine.apply(this); }), Ui.lp(this, 6));
        hoursBox.setVisibility(Prefs.trigger(this) == Prefs.TRIGGER_HOURS ? View.VISIBLE : View.GONE);
        t.addView(hoursBox);
        svcBox.addView(Ui.divider(this));
        svcBox.addView(Ui.switchRow(this, "Layanan layar aktif", "Layanan kecil dengan notifikasi minimal, hanya mendengarkan layar menyala. Tanpa polling. Bila dimatikan, kutipan berganti paling lambat tiap 3 jam.",
                Prefs.serviceOn(this), v -> { Prefs.put(this, "service_on", v); Engine.apply(this); }));
        svcBox.setVisibility(Prefs.trigger(this) <= Prefs.TRIGGER_UNLOCK ? View.VISIBLE : View.GONE);
        t.addView(svcBox);
        t.addView(Ui.divider(this));
        t.addView(Ui.button(this, "Ganti sekarang", 1, v -> { Engine.change(this); Ui.toast(this, "Kutipan diganti"); }));
        c.addView(t);

        // Isi kutipan
        c.addView(Ui.section(this, "Isi kutipan"));
        LinearLayout k = Ui.card(this);
        k.addView(Ui.text(this, "Jenis", 15.5f, p.text, true));
        k.addView(Ui.segmented(this, new String[]{"Campur", "Ayat saja", "Hadis saja"}, Prefs.kind(this), i -> { Prefs.put(this, "kind", i); Engine.change(this); }), Ui.lp(this, 8));
        k.addView(Ui.divider(this));
        k.addView(Ui.text(this, "Favorit", 15.5f, p.text, true));
        k.addView(Ui.segmented(this, new String[]{"Biasa", "Lebih sering", "Hanya favorit"}, Prefs.favMode(this), i -> {
            Prefs.put(this, "fav_mode", i);
            if (i == Quotes.FAV_ONLY && Prefs.set(this, "favs").isEmpty()) Ui.toastLong(this, "Belum ada favorit. Simpan dengan tombol ♡ di layar penuh.");
        }), Ui.lp(this, 8));
        k.addView(Ui.divider(this));
        LinearLayout hijriBox = Ui.vbox(this);
        k.addView(Ui.switchRow(this, "Sesuaikan dengan waktu dan hari", "Pagi, siang, sore, malam punya tema berbeda. Khusus Jumat, Senin-Kamis, Ramadan, dan 1-10 Zulhijah.",
                Prefs.timeAware(this), v -> { Prefs.put(this, "time_aware", v); hijriBox.setVisibility(v ? View.VISIBLE : View.GONE); }));
        TextView hijriNow = Ui.caption(this, "");
        Runnable hijriText = () -> hijriNow.setText("Hari ini: " + Occasions.hijriText(LocalDate.now(), Prefs.hijriOffset(this)) + " (perkiraan Umm al-Qura).");
        hijriText.run();
        hijriBox.addView(Ui.slider(this, "Geser tanggal Hijriah", -2, 2, Prefs.hijriOffset(this),
                v -> (v > 0 ? "+" : "") + v + " hari", v -> { Prefs.put(this, "hijri_offset", v); hijriText.run(); }, null), Ui.lp(this, 8));
        hijriBox.addView(hijriNow);
        hijriBox.setVisibility(Prefs.timeAware(this) ? View.VISIBLE : View.GONE);
        k.addView(hijriBox);
        k.addView(Ui.divider(this));
        k.addView(Ui.row(this, R.drawable.ic_tag, "Kelola tema", themesSummary(), v -> startActivity(new Intent(this, ThemesActivity.class))));
        c.addView(k);

        // Tampilan aplikasi
        c.addView(Ui.section(this, "Tampilan aplikasi"));
        LinearLayout a = Ui.card(this);
        a.addView(Ui.text(this, "Tema aplikasi", 15.5f, p.text, true));
        a.addView(Ui.segmented(this, new String[]{"Ikuti sistem", "Terang", "Gelap"}, Prefs.appTheme(this), i -> {
            Prefs.put(this, "app_theme", i);
            recreate();
        }), Ui.lp(this, 8));
        a.addView(Ui.divider(this));
        a.addView(Ui.text(this, "Huruf Arab di layar penuh", 15.5f, p.text, true));
        a.addView(Ui.choices(this, new String[]{"Amiri Quran (rasm mushaf)", "Amiri", "Bawaan sistem"},
                new android.graphics.Typeface[]{Ui.font(this, 5), Ui.font(this, 6), Ui.font(this, 7)}, Prefs.arabFont(this), i -> Prefs.put(this, "arab_font", i)), Ui.lp(this, 4));
        a.addView(Ui.divider(this));
        a.addView(Ui.switchRow(this, "Tampilkan teks Latin ayat di layar penuh", null, Prefs.b(this, "latin", true), v -> Prefs.put(this, "latin", v)));
        c.addView(a);

        // Mode tenang
        c.addView(Ui.section(this, "Mode tenang malam"));
        LinearLayout q = Ui.card(this);
        LinearLayout quietBox = Ui.vbox(this);
        q.addView(Ui.switchRow(this, "Aktifkan jam tidur", "Selama jam tidur kutipan tidak berganti sendiri, dan layar penuh dibuat redup dengan warna lembut agar tidak menyilaukan.",
                Prefs.b(this, "quiet_on", false), v -> { Prefs.put(this, "quiet_on", v); quietBox.setVisibility(v ? View.VISIBLE : View.GONE); }));
        quietBox.addView(Ui.text(this, "Mulai", 14, p.text2, true), Ui.lp(this, 8));
        quietBox.addView(Ui.segmented(this, hours(QUIET_START), indexOf(QUIET_START, Prefs.i(this, "quiet_start", 22), 2), i -> Prefs.put(this, "quiet_start", QUIET_START[i])), Ui.lp(this, 6));
        quietBox.addView(Ui.text(this, "Selesai", 14, p.text2, true), Ui.lp(this, 12));
        quietBox.addView(Ui.segmented(this, hours(QUIET_END), indexOf(QUIET_END, Prefs.i(this, "quiet_end", 4), 1), i -> Prefs.put(this, "quiet_end", QUIET_END[i])), Ui.lp(this, 6));
        quietBox.setVisibility(Prefs.b(this, "quiet_on", false) ? View.VISIBLE : View.GONE);
        q.addView(quietBox);
        c.addView(q);

        // Pengingat harian
        c.addView(Ui.section(this, "Pengingat harian"));
        LinearLayout d = Ui.card(this);
        LinearLayout dailyBox = Ui.vbox(this);
        d.addView(Ui.switchRow(this, "Kirim satu kutipan sebagai notifikasi", "Opsional, bawaan mati. Kutipan widget diganti pada jam pilihan lalu dikirim sebagai notifikasi, dengan tombol Favorit dan Bagikan.",
                Prefs.b(this, "daily_on", false), v -> {
                    Prefs.put(this, "daily_on", v);
                    dailyBox.setVisibility(v ? View.VISIBLE : View.GONE);
                    if (v) askNotifications();
                    Engine.applyDaily(this);
                }));
        dailyBox.addView(Ui.text(this, "Jam", 14, p.text2, true), Ui.lp(this, 8));
        LinearLayout hrs = Ui.hbox(this);
        TextView[] hc = new TextView[DAILY_HOURS.length];
        int curH = Prefs.i(this, "daily_hour", 6);
        for (int i = 0; i < DAILY_HOURS.length; i++) {
            final int idx = i;
            hc[i] = Ui.chip(this, Ui.hhmm(DAILY_HOURS[i]), DAILY_HOURS[i] == curH, v -> {
                Prefs.put(this, "daily_hour", DAILY_HOURS[idx]);
                for (int j = 0; j < hc.length; j++) Ui.styleChip(hc[j], j == idx);
                Engine.applyDaily(this);
            });
            hrs.addView(hc[i], Ui.wrap(this, i == 0 ? 0 : 8));
        }
        dailyBox.addView(Ui.chipRow(this, hrs), Ui.lp(this, 6));
        if (Build.VERSION.SDK_INT >= 31) {
            AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
            if (!am.canScheduleExactAlarms()) {
                dailyBox.addView(Ui.row(this, R.drawable.ic_clock, "Izinkan pengingat tepat waktu", "Tanpa izin ini Android bisa menunda notifikasi beberapa menit.",
                        v -> {
                            try { startActivity(new Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:" + getPackageName()))); }
                            catch (Exception e) { Ui.toast(this, "Pengaturan tidak tersedia di HP ini."); }
                        }), Ui.lp(this, 8));
            }
        }
        dailyBox.addView(Ui.button(this, "Kirim contoh sekarang", 2, v -> {
            askNotifications();
            new Thread(() -> DailyReceiver.post(this, Engine.current(this))).start();
        }), Ui.lp(this, 6));
        dailyBox.setVisibility(Prefs.b(this, "daily_on", false) ? View.VISIBLE : View.GONE);
        d.addView(dailyBox);
        c.addView(d);

        // Bagikan
        c.addView(Ui.section(this, "Bagikan"));
        LinearLayout s = Ui.card(this);
        s.addView(Ui.choices(this, new String[]{"Tanya setiap kali (teks atau gambar)", "Selalu teks saja", "Selalu dengan gambar"}, null,
                Prefs.i(this, "share_mode", 0), i -> Prefs.put(this, "share_mode", i)));
        s.addView(Ui.caption(this, "Gambar tersedia dalam ukuran Feed 4:5, Story 9:16, dan Persegi, dengan tujuh pilihan latar."), Ui.lp(this, 4));
        c.addView(s);

        // Baterai
        c.addView(Ui.section(this, "Agar tidak dimatikan sistem"));
        LinearLayout bt = Ui.card(this);
        bt.addView(Ui.row(this, R.drawable.ic_battery, Actions.batteryFree(this) ? "Baterai: tidak dibatasi ✓" : "Buka pengaturan baterai",
                "Set baterai aplikasi ke \"Tidak dibatasi\". Di Xiaomi/Oppo/Vivo aktifkan juga \"Mulai otomatis\".", v -> Actions.batterySettings(this)));
        c.addView(bt);

        // Cadangan
        c.addView(Ui.section(this, "Cadangan"));
        LinearLayout bk = Ui.card(this);
        bk.addView(Ui.body(this, "Favorit, kutipan disembunyikan, tema, dan pengaturan disimpan sebagai teks. Simpan teksnya di catatan, kirim ke diri sendiri, atau simpan sebagai berkas."));
        LinearLayout r1 = Ui.hbox(this);
        r1.addView(Ui.button(this, "Ekspor teks", 1, v -> exportText()), Ui.weight(1, 0, this));
        r1.addView(Ui.button(this, "Simpan berkas", 1, v -> exportFile()), Ui.weight(1, 10, this));
        bk.addView(r1, Ui.lp(this, 12));
        LinearLayout r2 = Ui.hbox(this);
        r2.addView(Ui.button(this, "Impor dari papan klip", 1, v -> importClipboard()), Ui.weight(1, 0, this));
        r2.addView(Ui.button(this, "Buka berkas", 1, v -> importFile()), Ui.weight(1, 10, this));
        bk.addView(r2, Ui.lp(this, 10));
        c.addView(bk);

        // Pembaruan
        c.addView(Ui.section(this, "Pembaruan"));
        LinearLayout up = Ui.card(this);
        up.addView(Ui.switchRow(this, "Periksa pembaruan otomatis", "Hanya saat aplikasi dibuka, paling sering sekali per 12 jam. Tanpa layanan latar.",
                Prefs.b(this, "auto_update", true), v -> Prefs.put(this, "auto_update", v)));
        up.addView(Ui.divider(this));
        up.addView(Ui.row(this, R.drawable.ic_download, "Periksa sekarang", "Versi terpasang " + Updates.versionName(this), v -> {
            Ui.toast(this, "Memeriksa…");
            Updates.check(this, r -> {
                if (r instanceof Updater.Info) Updates.showDialog(this, (Updater.Info) r);
                else if (r == null) Ui.toast(this, "Sudah versi terbaru.");
                else Ui.toastLong(this, "Gagal memeriksa: " + r);
            });
        }));
        c.addView(up);

        // Lainnya
        c.addView(Ui.section(this, "Lainnya"));
        LinearLayout o = Ui.card(this);
        o.addView(Ui.row(this, R.drawable.ic_help, "Cara pakai", null, v -> startActivity(new Intent(this, HelpActivity.class))));
        o.addView(Ui.row(this, R.drawable.ic_info, "Tentang", "Sumber data, metode verifikasi, dan lisensi", v -> startActivity(new Intent(this, AboutActivity.class))));
        c.addView(o);
        return scrollPage(c);
    }

    private String themesSummary() {
        int off = Prefs.set(this, "blocked_tags").size();
        return off == 0 ? "Semua tema aktif" : off + " tema dimatikan";
    }

    private static String[] hours(int[] h) {
        String[] s = new String[h.length];
        for (int i = 0; i < h.length; i++) s[i] = Ui.hhmm(h[i]);
        return s;
    }

    private static int indexOf(int[] a, int v, int def) {
        for (int i = 0; i < a.length; i++) if (a[i] == v) return i;
        return def;
    }

    void askNotifications() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIF);
        }
    }

    // ---------------- Cadangan ----------------

    private void exportText() {
        try {
            String s = Backup.export(this);
            ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("Cadangan 1 Hari 1 Ayat", s));
            startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, s), "Simpan cadangan"));
            Ui.toast(this, "Cadangan disalin ke papan klip");
        } catch (Exception e) {
            Ui.toastLong(this, "Gagal membuat cadangan: " + e.getMessage());
        }
    }

    private void exportFile() {
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType("application/json").putExtra(Intent.EXTRA_TITLE, "cadangan-1hari1ayat-" + LocalDate.now() + ".json");
        try { startActivityForResult(i, REQ_EXPORT); } catch (Exception e) { Ui.toast(this, "Tidak ada aplikasi berkas."); }
    }

    private void importFile() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
        try { startActivityForResult(i, REQ_IMPORT); } catch (Exception e) { Ui.toast(this, "Tidak ada aplikasi berkas."); }
    }

    private void importClipboard() {
        ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        ClipData cd = cm.getPrimaryClip();
        String text = cd != null && cd.getItemCount() > 0 && cd.getItemAt(0).getText() != null ? cd.getItemAt(0).getText().toString() : "";
        if (text.trim().isEmpty()) { Ui.toastLong(this, "Papan klip kosong. Salin dulu teks cadangan."); return; }
        confirmImport(text);
    }

    private void confirmImport(String text) {
        Ui.dialog(this).setTitle("Pulihkan cadangan?")
                .setMessage("Favorit dan kutipan tersembunyi akan digabung. Pengaturan lain akan ditimpa.")
                .setPositiveButton("Pulihkan", (d, w) -> {
                    try {
                        Ui.toastLong(this, Backup.importFrom(this, text));
                        Engine.apply(this);
                        Widgets.updateAll(this);
                        recreate();
                    } catch (IllegalArgumentException e) {
                        Ui.toastLong(this, e.getMessage());
                    }
                }).setNegativeButton("Batal", null).show();
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (res != RESULT_OK || data == null || data.getData() == null) return;
        Uri u = data.getData();
        if (req == REQ_EXPORT) {
            try (OutputStream out = getContentResolver().openOutputStream(u)) {
                out.write(Backup.export(this).getBytes("UTF-8"));
                Ui.toast(this, "Cadangan tersimpan");
            } catch (Exception e) {
                Ui.toastLong(this, "Gagal menyimpan: " + e.getMessage());
            }
        } else if (req == REQ_IMPORT) {
            try (InputStream in = getContentResolver().openInputStream(u)) {
                ByteArrayOutputStream o = new ByteArrayOutputStream();
                byte[] b = new byte[8192];
                int n;
                while ((n = in.read(b)) > 0 && o.size() < 2_000_000) o.write(b, 0, n);
                confirmImport(o.toString("UTF-8"));
            } catch (Exception e) {
                Ui.toastLong(this, "Gagal membaca berkas: " + e.getMessage());
            }
        }
    }
}
