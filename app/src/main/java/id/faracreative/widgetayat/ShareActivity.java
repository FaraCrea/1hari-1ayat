package id.faracreative.widgetayat;

import android.app.Activity;
import android.content.ClipData;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/** Bagikan: hanya teks, atau kartu gambar 4:5 dengan pilihan latar. Pratinjau dirender di thread latar. */
public class ShareActivity extends Activity {
    static final String EXTRA_INDEX = "index";

    private final Handler ui = new Handler(Looper.getMainLooper());
    private Quotes.Quote quote;
    private boolean image = true;
    private int bg;
    private boolean arab;
    private int sizePct = 100;
    private boolean header = true, grain;
    private int renderToken;
    private Bitmap current;

    private ImageView preview;
    private TextView hint;
    private View imageOptions;
    private boolean previewOpen = true;
    private TextView previewToggle;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Ui.BG);
        getWindow().setNavigationBarColor(Ui.BG);
        int idx = getIntent().getIntExtra(EXTRA_INDEX, -1);
        Quotes.Quote q = idx >= 0 ? QuoteManager.get(this, idx) : null;
        quote = q != null ? q : QuoteManager.current(this);
        if (quote == null) {
            finish();
            return;
        }
        bg = Settings.shareBg(this);
        arab = Settings.shareArab(this) && !quote.arab.isEmpty();
        image = Settings.shareMode(this) != Settings.SHARE_TEXT;
        sizePct = Settings.shareSize(this);
        header = Settings.shareHeader(this);
        grain = Settings.shareGrain(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(Ui.dp(this, 18), Ui.dp(this, 28), Ui.dp(this, 18), Ui.dp(this, 24));
        root.addView(Ui.text(this, "Bagikan", 26, Ui.TEXT, true));

        root.addView(Ui.segmented(this, new String[]{"Hanya teks", "Dengan gambar"}, image ? 1 : 0, i -> {
            image = i == 1;
            sync();
        }), Ui.lp(this, 16));

        previewToggle = Ui.text(this, "Pratinjau  ▾", 14, Ui.GOLD, true);
        previewToggle.setPadding(Ui.dp(this, 4), Ui.dp(this, 10), 0, Ui.dp(this, 4));
        previewToggle.setOnClickListener(v -> {
            previewOpen = !previewOpen;
            sync();
        });
        root.addView(previewToggle, Ui.lp(this, 12));
        preview = new ImageView(this);
        preview.setAdjustViewBounds(true);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        preview.setBackground(Ui.round(Ui.CARD, 14, this));
        hint = Ui.text(this, "", 13, Ui.MUTED, false);
        hint.setPadding(Ui.dp(this, 4), Ui.dp(this, 12), 0, 0);
        root.addView(preview, Ui.lp(this, 16));
        root.addView(hint);

        LinearLayout opts = new LinearLayout(this);
        opts.setOrientation(LinearLayout.VERTICAL);
        opts.addView(Ui.labelBlock(this, "Latar", null), Ui.lp(this, 16));
        opts.addView(Ui.segmented(this, ShareImage.NAMES, bg, i -> {
            bg = i;
            Settings.setShareBg(this, i);
            render();
        }), Ui.lp(this, 8));
        if (!quote.arab.isEmpty()) {
            opts.addView(Ui.switchRow(this, "Sertakan teks Arab", arab, on -> {
                arab = on;
                Settings.setShareArab(this, on);
                render();
            }), Ui.lp(this, 8));
        }
        TextView sizeLabel = Ui.text(this, "", 14, Ui.TEXT, false);
        Runnable setSizeLabel = () -> sizeLabel.setText("Ukuran teks: " + sizePct + "%");
        setSizeLabel.run();
        opts.addView(sizeLabel, Ui.lp(this, 14));
        opts.addView(Ui.seek(this, 80, sizePct - 60, p -> {
            sizePct = p + 60;
            setSizeLabel.run();
        }, () -> {
            Settings.setShareSize(this, sizePct);
            render();
        }));
        opts.addView(Ui.switchRow(this, "Tampilkan label atas (mis. Hadis · Akhlak Terpuji)", header, on -> {
            header = on;
            Settings.setShareHeader(this, on);
            render();
        }), Ui.lp(this, 6));
        opts.addView(Ui.switchRow(this, "Tekstur grain halus", grain, on -> {
            grain = on;
            Settings.setShareGrain(this, on);
            render();
        }));
        imageOptions = opts;
        root.addView(opts);

        root.addView(Ui.button(this, "Bagikan", true, v -> share()), Ui.lp(this, 20));

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(Ui.BG);
        sv.addView(root, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(sv);
        sync();
    }

    private void sync() {
        imageOptions.setVisibility(image ? View.VISIBLE : View.GONE);
        previewToggle.setVisibility(image ? View.VISIBLE : View.GONE);
        previewToggle.setText(previewOpen ? "Pratinjau  ▾" : "Pratinjau  ▸");
        if (image) {
            preview.setVisibility(previewOpen ? View.VISIBLE : View.GONE);
            if (current == null) render();
        } else {
            preview.setVisibility(View.GONE);
            hint.setText(quote.shareText());
        }
    }

    private void render() {
        final int token = ++renderToken;
        hint.setText("Menyiapkan gambar…");
        final int bgNow = bg;
        final boolean arabNow = arab;
        final int sizeNow = sizePct;
        final boolean headerNow = header, grainNow = grain;
        new Thread(() -> {
            Bitmap bmp = null;
            try {
                int font = Appearance.load(this, 0).font;
                try {
                    bmp = ShareImage.render(getApplicationContext(), quote, bgNow, arabNow, font, sizeNow, headerNow,
                            grainNow, 2);
                } catch (OutOfMemoryError e) {
                    bmp = ShareImage.render(getApplicationContext(), quote, bgNow, arabNow, font, sizeNow, headerNow,
                            grainNow, 1);
                }
            } catch (RuntimeException | OutOfMemoryError e) {
                // dilaporkan lewat hint di bawah
            }
            final Bitmap result = bmp;
            ui.post(() -> {
                if (token != renderToken || isFinishing()) return;
                if (result == null) {
                    hint.setText("Gagal membuat gambar. Pakai \"Hanya teks\".");
                    return;
                }
                current = result;
                android.graphics.drawable.BitmapDrawable bd = new android.graphics.drawable.BitmapDrawable(getResources(), result);
                bd.setFilterBitmap(true);
                bd.setAntiAlias(true);
                preview.setImageDrawable(bd);
                hint.setText("2160 × 2700 (4:5), siap untuk Instagram dan Threads.");
            });
        }, "share-render").start();
    }

    private void share() {
        if (!image) {
            Intent i = new Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, quote.shareText());
            startActivity(Intent.createChooser(i, "Bagikan"));
            return;
        }
        if (current == null) {
            Toast.makeText(this, "Gambar belum siap.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            File dir = new File(getCacheDir(), "share");
            dir.mkdirs();
            File f = new File(dir, "kutipan.png");
            try (FileOutputStream os = new FileOutputStream(f)) {
                current.compress(Bitmap.CompressFormat.PNG, 100, os);
            }
            Uri uri = FileShareProvider.uriFor("share", f.getName());
            Intent i = new Intent(Intent.ACTION_SEND).setType("image/png")
                    .putExtra(Intent.EXTRA_STREAM, uri)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            i.setClipData(ClipData.newRawUri("kutipan", uri));
            startActivity(Intent.createChooser(i, "Bagikan"));
        } catch (IOException e) {
            Toast.makeText(this, "Gagal menyimpan gambar: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
