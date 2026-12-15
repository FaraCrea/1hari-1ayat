package id.faracreative.widgetayat;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

/**
 * Layar penuh: kartu Arab (+Latin), Terjemah (+sumber), Renungan, Penjelasan, Dasar; tombol Favorit / Bagikan / Salin /
 * Pengaturan / Berikutnya. Semua kartu memakai ukuran huruf yang sama. Pada jam tenang layar diredupkan.
 */
public class QuoteActivity extends Activity {
    static final String EXTRA_INDEX = "index";

    private Quotes.Quote quote;
    private boolean quiet;
    private int cText, cGold, cMuted, cBg, cCard;

    private ScrollView scroll;
    private TextView tag, ar, latin, text, source, expl, basis, ren;
    private LinearLayout arCard, transCard, explCard, basisCard, renCard;
    private Button fav;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        quiet = Settings.quietNow(this);
        cBg = quiet ? 0xFF000000 : Ui.BG;
        cCard = quiet ? 0xFF0B0D10 : Ui.CARD;
        cText = quiet ? 0xFFB8B2A6 : Ui.TEXT;
        cGold = quiet ? 0xFF9C8452 : Ui.GOLD;
        cMuted = quiet ? 0xFF6F7680 : Ui.MUTED;
        if (quiet) {
            WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.screenBrightness = 0.06f;
            getWindow().setAttributes(lp);
        }
        getWindow().setStatusBarColor(cBg);
        getWindow().setNavigationBarColor(cBg);

        Appearance ap = Appearance.load(this, 0);
        Typeface face = Fonts.get(this, ap.font);
        int pad = Ui.dp(this, 20);
        int uniform = Math.max(15, ap.sizeSp + 2); // satu ukuran untuk terjemah, renungan, penjelasan

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(pad, Ui.dp(this, 28), pad, Ui.dp(this, 16));

        tag = Ui.text(this, "", 12, cGold, true);
        tag.setLetterSpacing(0.12f);
        tag.setPadding(Ui.dp(this, 4), 0, 0, Ui.dp(this, 12));
        content.addView(tag);

        // Kartu Arab (+ Latin)
        arCard = card("ARAB");
        ar = Ui.text(this, "", uniform + 9, cText, false);
        ar.setTypeface(Typeface.SERIF);
        ar.setTextDirection(View.TEXT_DIRECTION_RTL);
        ar.setGravity(Gravity.END);
        ar.setLineSpacing(0, 1.5f);
        ar.setPadding(0, Ui.dp(this, 10), 0, 0);
        arCard.addView(ar);
        latin = Ui.text(this, "", Math.max(13, uniform - 3), cMuted, false);
        latin.setTypeface(Typeface.create(face, Typeface.ITALIC));
        latin.setLineSpacing(0, 1.25f);
        latin.setPadding(0, Ui.dp(this, 12), 0, 0);
        arCard.addView(latin);
        content.addView(arCard, Ui.lp(this, 0));

        // Kartu Terjemah (+ sumber, rapat di bawah teks)
        transCard = card("TERJEMAH");
        text = Ui.text(this, "", uniform, cText, false);
        text.setTypeface(face);
        text.setLineSpacing(0, 1.25f);
        text.setPadding(0, Ui.dp(this, 10), 0, 0);
        transCard.addView(text);
        source = Ui.text(this, "", 12, cGold, true);
        source.setLetterSpacing(0.06f);
        source.setPadding(0, Ui.dp(this, 8), 0, 0);
        transCard.addView(source);
        content.addView(transCard, Ui.lp(this, 12));

        renCard = card("RENUNGAN");
        ren = body(uniform, face);
        renCard.addView(ren);
        content.addView(renCard, Ui.lp(this, 12));

        explCard = card("PENJELASAN");
        expl = body(uniform, face);
        explCard.addView(expl);
        content.addView(explCard, Ui.lp(this, 12));

        basisCard = card("DASAR");
        basis = body(13, Typeface.SANS_SERIF);
        basis.setTextColor(cMuted);
        basisCard.addView(basis);
        content.addView(basisCard, Ui.lp(this, 12));

        scroll = new ScrollView(this);
        scroll.addView(content, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.VERTICAL);
        bar.setPadding(pad, Ui.dp(this, 8), pad, Ui.dp(this, 16));
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        fav = Ui.button(this, "♡ Favorit", false, v -> toggleFav());
        Button share = Ui.button(this, "Bagikan", false, v -> share());
        Button copy = Ui.button(this, "Salin", false, v -> copy());
        for (Button x : new Button[]{fav, share, copy}) addWeighted(row, x, 1);
        bar.addView(row);
        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        addWeighted(row2, Ui.button(this, "⚙ Pengaturan", false,
                v -> startActivity(new Intent(this, MainActivity.class))), 1);
        addWeighted(row2, Ui.button(this, "Berikutnya", true, v -> next()), 1.2f);
        bar.addView(row2, Ui.lp(this, 6));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(cBg);
        root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        root.addView(bar);
        setContentView(root);
        load(getIntent());
    }

    private LinearLayout card(String title) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Ui.round(cCard, 16, this));
        card.setPadding(Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 16), Ui.dp(this, 16));
        TextView t = Ui.text(this, title, 11, cGold, true);
        t.setLetterSpacing(0.12f);
        card.addView(t);
        return card;
    }

    private TextView body(int sp, Typeface face) {
        TextView t = Ui.text(this, "", sp, cText, false);
        t.setTypeface(face);
        t.setLineSpacing(0, 1.25f);
        t.setPadding(0, Ui.dp(this, 8), 0, 0);
        return t;
    }

    private void addWeighted(LinearLayout row, Button x, float weight) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, weight);
        p.rightMargin = Ui.dp(this, 4);
        p.leftMargin = Ui.dp(this, 4);
        x.setPadding(Ui.dp(this, 4), Ui.dp(this, 11), Ui.dp(this, 4), Ui.dp(this, 11));
        row.addView(x, p);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        load(intent);
    }

    private void load(Intent i) {
        int idx = i == null ? -1 : i.getIntExtra(EXTRA_INDEX, -1);
        Quotes.Quote q = idx >= 0 ? QuoteManager.get(this, idx) : null;
        quote = q != null ? q : QuoteManager.current(this);
        render();
    }

    private void render() {
        if (quote == null) return;
        tag.setText(quote.header().toUpperCase(Locale.ROOT));
        arCard.setVisibility(quote.arab.isEmpty() ? View.GONE : View.VISIBLE);
        ar.setText(quote.arab);
        boolean showLatin = Settings.latin(this) && !quote.latin.isEmpty();
        latin.setVisibility(showLatin ? View.VISIBLE : View.GONE);
        latin.setText(quote.latin);
        text.setText(quote.text);
        source.setText(quote.source.toUpperCase(Locale.ROOT));
        renCard.setVisibility(quote.renungan.isEmpty() ? View.GONE : View.VISIBLE);
        ren.setText(quote.renungan);
        explCard.setVisibility(quote.expl.isEmpty() ? View.GONE : View.VISIBLE);
        expl.setText(quote.expl);
        basisCard.setVisibility(quote.basis.isEmpty() ? View.GONE : View.VISIBLE);
        basis.setText(quote.basis);
        updateFav();
        scroll.scrollTo(0, 0);
    }

    private void updateFav() {
        boolean on = quote != null && Settings.favs(this).contains(quote.key());
        fav.setText(on ? "❤ Favorit" : "♡ Favorit");
    }

    private void toggleFav() {
        if (quote == null) return;
        boolean now = Settings.toggleFav(this, quote.key());
        updateFav();
        Toast.makeText(this, now ? "Disimpan ke favorit" : "Dihapus dari favorit", Toast.LENGTH_SHORT).show();
    }

    private void next() {
        quote = QuoteManager.change(this);
        WidgetUpdater.refresh(this);
        render();
    }

    private void share() {
        if (quote == null) return;
        if (Settings.shareMode(this) == Settings.SHARE_TEXT) {
            Intent i = new Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, quote.shareText());
            startActivity(Intent.createChooser(i, "Bagikan"));
        } else {
            startActivity(new Intent(this, ShareActivity.class).putExtra(ShareActivity.EXTRA_INDEX, quote.index));
        }
    }

    private void copy() {
        if (quote == null) return;
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("Kutipan", quote.shareText()));
        Toast.makeText(this, "Disalin", Toast.LENGTH_SHORT).show();
    }
}
