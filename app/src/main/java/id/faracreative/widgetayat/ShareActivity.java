package id.faracreative.widgetayat;

import android.Manifest;
import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

/** Bagikan sebagai teks atau gambar, dengan pratinjau, tujuh latar, tiga ukuran, dan simpan ke galeri. */
public class ShareActivity extends Activity {
    private Quotes.Quote quote;
    private final ShareRenderer.Opts o = new ShareRenderer.Opts();
    private boolean image;
    private ImageView preview;
    private TextView hint;
    private LinearLayout imageOptions;
    private TextView textPreview;
    private int token;
    private View saveBtn;
    private boolean busy;

    @Override
    protected void onCreate(Bundle b) {
        Ui.theme(this);
        super.onCreate(b);
        int idx = getIntent().getIntExtra("index", -1);
        quote = idx >= 0 ? Store.get(this, idx) : Engine.current(this);
        if (quote == null) { finish(); return; }
        o.bg = Math.max(0, Math.min(ShareRenderer.BG_NAMES.length - 1, Prefs.i(this, "share_bg", 0)));
        o.ratio = Math.max(0, Math.min(2, Prefs.i(this, "share_ratio", 0)));
        o.arab = Prefs.b(this, "share_arab", true) && !quote.arab.isEmpty();
        o.sizePct = Math.max(60, Math.min(140, Prefs.i(this, "share_size", 100)));
        o.header = Prefs.b(this, "share_header", true);
        o.grain = Prefs.b(this, "share_grain", false);
        o.footer = Prefs.b(this, "share_footer", true);
        image = getIntent().getBooleanExtra("image", true);

        Ui.Pal p = Ui.pal(this);
        LinearLayout c = Ui.page(this, "Bagikan");
        c.addView(Ui.segmented(this, new String[]{"Hanya teks", "Dengan gambar"}, image ? 1 : 0, i -> { image = i == 1; sync(); }));

        preview = new ImageView(this);
        preview.setAdjustViewBounds(true);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        preview.setBackground(Ui.round(p.surface2, 16, this));
        preview.setClipToOutline(true);
        c.addView(preview, Ui.lp(this, 16));
        hint = Ui.caption(this, "");
        c.addView(hint, Ui.lp(this, 6));
        textPreview = Ui.body(this, quote.shareText(true, false));
        textPreview.setBackground(Ui.outline(p.surface, p.line, 16, this));
        int pad = Ui.dp(this, 16);
        textPreview.setPadding(pad, pad, pad, pad);
        textPreview.setTextIsSelectable(true);
        c.addView(textPreview, Ui.lp(this, 16));

        imageOptions = Ui.vbox(this);
        imageOptions.addView(Ui.section(this, "Ukuran"));
        imageOptions.addView(Ui.segmented(this, ShareRenderer.RATIO_NAMES, o.ratio, i -> { o.ratio = i; Prefs.put(this, "share_ratio", i); render(); }));
        imageOptions.addView(Ui.section(this, "Latar"));
        LinearLayout chips = Ui.hbox(this);
        TextView[] cs = new TextView[ShareRenderer.BG_NAMES.length];
        for (int i = 0; i < cs.length; i++) {
            final int k = i;
            cs[i] = Ui.chip(this, ShareRenderer.BG_NAMES[i], i == o.bg, v -> {
                o.bg = k;
                Prefs.put(this, "share_bg", k);
                for (int j = 0; j < cs.length; j++) Ui.styleChip(cs[j], j == k);
                render();
            });
            chips.addView(cs[i], Ui.wrap(this, i == 0 ? 0 : 8));
        }
        imageOptions.addView(Ui.chipRow(this, chips));
        LinearLayout card = Ui.card(this);
        card.addView(Ui.slider(this, "Ukuran teks", 60, 140, o.sizePct, v -> v + "%",
                v -> { o.sizePct = v; Prefs.put(this, "share_size", v); }, this::render));
        if (!quote.arab.isEmpty()) {
            card.addView(Ui.divider(this));
            card.addView(Ui.switchRow(this, "Sertakan teks Arab", null, o.arab, v -> { o.arab = v; Prefs.put(this, "share_arab", v); render(); }));
        }
        card.addView(Ui.switchRow(this, "Tampilkan label atas", "Mis. Hadis · Akhlak Terpuji", o.header, v -> { o.header = v; Prefs.put(this, "share_header", v); render(); }));
        card.addView(Ui.switchRow(this, "Tanda kecil di bawah", "Tulisan \"1 Hari 1 Ayat\"", o.footer, v -> { o.footer = v; Prefs.put(this, "share_footer", v); render(); }));
        card.addView(Ui.switchRow(this, "Tekstur grain halus", null, o.grain, v -> { o.grain = v; Prefs.put(this, "share_grain", v); render(); }));
        imageOptions.addView(card, Ui.lp(this, 14));
        c.addView(imageOptions);

        LinearLayout btns = Ui.bottomBar(this, c);
        TextView save = Ui.button(this, "Simpan ke galeri", 1, v -> save());
        saveBtn = save;
        TextView share = Ui.button(this, "Bagikan", 0, v -> share());
        btns.addView(save, Ui.weight(1, 0, this));
        btns.addView(share, Ui.weight(1, 10, this));
        sync();
    }

    private void sync() {
        imageOptions.setVisibility(image ? View.VISIBLE : View.GONE);
        preview.setVisibility(image ? View.VISIBLE : View.GONE);
        hint.setVisibility(image ? View.VISIBLE : View.GONE);
        textPreview.setVisibility(image ? View.GONE : View.VISIBLE);
        saveBtn.setVisibility(image ? View.VISIBLE : View.GONE);
        if (image) render();
    }

    private void render() {
        if (!image) return;
        int t = ++token;
        hint.setText("Menyiapkan gambar…");
        ShareRenderer.Opts copy = copy();
        new Thread(() -> {
            Bitmap bmp = ShareRenderer.render(this, quote, copy, 720);
            runOnUiThread(() -> {
                if (t != token || isFinishing()) { bmp.recycle(); return; }
                preview.setImageBitmap(bmp);
                int w = 2160;
                hint.setText("Gambar " + w + " × " + ShareRenderer.height(w, copy.ratio) + " px");
            });
        }, "share-render").start();
    }

    private ShareRenderer.Opts copy() {
        ShareRenderer.Opts c = new ShareRenderer.Opts();
        c.bg = o.bg; c.ratio = o.ratio; c.arab = o.arab; c.sizePct = o.sizePct;
        c.header = o.header; c.grain = o.grain; c.footer = o.footer;
        return c;
    }

    private int fullWidth() { return o.ratio == 1 ? 1620 : 2160; }

    private void share() {
        if (!image) { Actions.shareText(this, quote); return; }
        if (busy) return;
        busy = true;
        hint.setText("Menyiapkan gambar…");
        ShareRenderer.Opts copy = copy();
        new Thread(() -> {
            try {
                Bitmap bmp = ShareRenderer.render(this, quote, copy, fullWidth());
                File dir = FileShareProvider.dir(this, "share");
                File[] old = dir.listFiles();
                if (old != null) for (File f : old) f.delete();
                File f = new File(dir, "ayat-" + quote.index + ".png");
                try (FileOutputStream out = new FileOutputStream(f)) { bmp.compress(Bitmap.CompressFormat.PNG, 100, out); }
                bmp.recycle();
                Uri u = FileShareProvider.uri("share", f.getName());
                Intent i = new Intent(Intent.ACTION_SEND).setType("image/png")
                        .putExtra(Intent.EXTRA_STREAM, u)
                        .putExtra(Intent.EXTRA_TEXT, quote.source)
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                i.setClipData(android.content.ClipData.newRawUri("", u));
                runOnUiThread(() -> { busy = false; hint.setText(""); startActivity(Intent.createChooser(i, "Bagikan gambar")); });
            } catch (Exception e) {
                runOnUiThread(() -> { busy = false; hint.setText(""); Ui.toastLong(this, "Gagal membuat gambar. Coba lagi."); });
            }
        }, "share-full").start();
    }

    private void save() {
        if (Build.VERSION.SDK_INT < 29 && checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 5);
            return;
        }
        if (busy) return;
        busy = true;
        hint.setText("Menyimpan…");
        ShareRenderer.Opts copy = copy();
        new Thread(() -> {
            String msg;
            try {
                Bitmap bmp = ShareRenderer.render(this, quote, copy, fullWidth());
                String name = "1hari1ayat-" + System.currentTimeMillis() + ".png";
                if (Build.VERSION.SDK_INT >= 29) {
                    ContentValues v = new ContentValues();
                    v.put(MediaStore.Images.Media.DISPLAY_NAME, name);
                    v.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
                    v.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/1 Hari 1 Ayat");
                    Uri u = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
                    try (OutputStream out = getContentResolver().openOutputStream(u)) { bmp.compress(Bitmap.CompressFormat.PNG, 100, out); }
                } else {
                    File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "1 Hari 1 Ayat");
                    dir.mkdirs();
                    File f = new File(dir, name);
                    try (FileOutputStream out = new FileOutputStream(f)) { bmp.compress(Bitmap.CompressFormat.PNG, 100, out); }
                    sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, Uri.fromFile(f)));
                }
                bmp.recycle();
                msg = "Tersimpan di Galeri › Pictures › 1 Hari 1 Ayat";
            } catch (Exception e) {
                msg = "Gagal menyimpan gambar. Pastikan memori HP tidak penuh, lalu coba lagi.";
            }
            String m = msg;
            runOnUiThread(() -> { busy = false; hint.setText(""); Ui.toastLong(this, m); });
        }, "share-save").start();
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] res) {
        if (code != 5) return;
        if (res.length > 0 && res[0] == PackageManager.PERMISSION_GRANTED) save();
        else Ui.toastLong(this, "Izin penyimpanan ditolak, gambar tidak bisa disimpan. Kamu tetap bisa Bagikan.");
    }
}
