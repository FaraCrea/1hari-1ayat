package id.faracreative.widgetayat;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextDirectionHeuristics;
import android.text.TextPaint;
import android.text.TextUtils;

import java.util.Locale;
import java.util.Random;

/**
 * Kartu bagikan 1080x1350 (4:5) dengan empat latar gelap-lembut yang digambar lewat kode (tanpa berkas gambar),
 * mengikuti spesifikasi: Senja, Malam &amp; Bulan, Lengkung, Laut. Teks: Arab (opsional), terjemah, sumber.
 * Grain halus (~20%, blend screen) di atas latar. Di sini ukuran huruf kartu boleh mengecil agar hadis panjang muat.
 */
final class ShareImage {
    static final int W = 1080, H = 1350;
    static final String[] NAMES = {"Senja", "Malam", "Lengkung", "Laut"};
    static final int[] ACCENT = {0xFFD8A9A0, 0xFFB9C9B8, 0xFFCDB27E, 0xFF9CC4BC};
    static final int CREAM = 0xFFECE5DA;

    private static float SC = 1f; // skala render (2 = 2160x2700) agar tajam; jari-jari blur ikut diskalakan

    private ShareImage() {
    }

    /** Gambar kartu. {@code scale} 2 = 2160x2700 (tajam). {@code sizePct} 60..140 = ukuran teks, 100 = bawaan. */
    static Bitmap render(Context c, Quotes.Quote q, int bg, boolean arab, int fontIdx, int sizePct, boolean showHeader,
                         boolean grain, int scale) {
        SC = scale;
        Bitmap bmp = Bitmap.createBitmap(W * scale, H * scale, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(bmp);
        cv.scale(scale, scale);
        switch (bg) {
            case 1:
                drawNight(cv);
                break;
            case 2:
                drawArch(cv);
                break;
            case 3:
                drawSea(cv);
                break;
            default:
                bg = 0;
                drawSunset(cv);
        }
        if (grain) {
            cv.save();
            cv.scale(1f / scale, 1f / scale);
            drawGrain(cv, W * scale, H * scale);
            cv.restore();
        }
        RectF box = bg == 2 ? new RectF(190, 340, 890, 1090) : new RectF(110, 190, 970, 1160);
        drawText(c, cv, q, box, ACCENT[bg], arab && !q.arab.isEmpty(), fontIdx, sizePct / 100f, showHeader);
        return bmp;
    }

    // ---- Latar

    private static Paint fill(int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        p.setColor(color);
        return p;
    }

    private static void vgradient(Canvas cv, int[] colors, float[] pos) {
        Paint p = new Paint(Paint.DITHER_FLAG);
        p.setDither(true);
        p.setShader(new LinearGradient(0, 0, 0, H, colors, pos, Shader.TileMode.CLAMP));
        cv.drawRect(0, 0, W, H, p);
    }

    private static void drawSunset(Canvas cv) {
        vgradient(cv, new int[]{0xFF1E1A28, 0xFF2D2333, 0xFF4A2F38, 0xFF5E3A3A}, new float[]{0f, 0.45f, 0.78f, 1f});
        // glow oval peach di tengah bawah, sebagian keluar canvas (lebar ~1100, tinggi ~680)
        Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        glow.setShader(new RadialGradient(540, H, 550, new int[]{Color.argb(107, 226, 150, 120), Color.argb(0, 226, 150, 120)},
                new float[]{0f, 1f}, Shader.TileMode.CLAMP));
        cv.save();
        cv.scale(1f, 680f / 1100f, 540, H);
        cv.drawCircle(540, H, 550, glow);
        cv.restore();
        // dua awan kabur tipis di 58-75% tinggi
        Paint cloud = fill(Color.argb(13, 255, 220, 200));
        cloud.setMaskFilter(new BlurMaskFilter(40 * SC, BlurMaskFilter.Blur.NORMAL));
        cv.drawOval(new RectF(120, H * 0.60f, 640, H * 0.60f + 90), cloud);
        cv.drawOval(new RectF(500, H * 0.70f, 1100, H * 0.70f + 100), cloud);
    }

    private static void drawNight(Canvas cv) {
        vgradient(cv, new int[]{0xFF141B26, 0xFF1B2433, 0xFF222B3A}, new float[]{0f, 0.6f, 1f});
        // glow halus bulan
        Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        glow.setShader(new RadialGradient(840, 150, 170, new int[]{Color.argb(60, 237, 230, 214), Color.argb(0, 237, 230, 214)},
                new float[]{0f, 1f}, Shader.TileMode.CLAMP));
        cv.drawCircle(840, 150, 170, glow);
        // bulan sabit (diameter ~120): lingkaran dikurangi lingkaran bergeser
        Path moon = new Path();
        moon.addCircle(840, 150, 60, Path.Direction.CW);
        Path cut = new Path();
        cut.addCircle(864, 136, 52, Path.Direction.CW);
        moon.op(cut, Path.Op.DIFFERENCE);
        Paint mp = fill(Color.argb(224, 237, 230, 214));
        cv.drawPath(moon, mp);
        // bintang kecil (titik 3 px)
        float[][] stars = {{120, 140, .35f}, {300, 280, .25f}, {470, 90, .45f}, {650, 340, .2f}, {980, 380, .3f},
                {210, 450, .22f}, {560, 210, .5f}};
        for (float[] s : stars) cv.drawCircle(s[0], s[1], 1.5f, fill(Color.argb(Math.round(255 * s[2]), 237, 227, 211)));
    }

    private static Path arch(float left, float right, float top, float bottom) {
        float r = (right - left) / 2f;
        Path p = new Path();
        p.moveTo(left, bottom);
        p.lineTo(left, top + r);
        p.arcTo(new RectF(left, top, right, top + 2 * r), 180, 180, false);
        p.lineTo(right, bottom);
        return p;
    }

    private static void drawArch(Canvas cv) {
        cv.drawColor(0xFF1E1E1C);
        Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
        line.setStyle(Paint.Style.STROKE);
        line.setColor(0xFFCDB27E);
        line.setStrokeWidth(2f);
        line.setAlpha(115);
        cv.drawPath(arch(60, 1020, 130, 1240), line);
        line.setStrokeWidth(1.5f);
        line.setAlpha(51);
        cv.drawPath(arch(84, 996, 154, 1240), line);
        line.setStrokeWidth(2f);
        line.setAlpha(115);
        cv.drawCircle(540, 112, 5, line);
    }

    private static void drawSea(Canvas cv) {
        cv.drawColor(0xFF17252A);
        Paint p = fill(0xFF21393F);
        p.setMaskFilter(new BlurMaskFilter(130 * SC, BlurMaskFilter.Blur.NORMAL));
        cv.drawCircle(80, 100, 380, p);
        p = fill(0xFF25323C);
        p.setMaskFilter(new BlurMaskFilter(130 * SC, BlurMaskFilter.Blur.NORMAL));
        cv.drawCircle(1000, 1260, 340, p);
        p = fill(0xFF1F3433);
        p.setAlpha(179);
        p.setMaskFilter(new BlurMaskFilter(110 * SC, BlurMaskFilter.Blur.NORMAL));
        cv.drawCircle(950, 210, 260, p);
    }

    private static void drawGrain(Canvas cv, int pxW, int pxH) {
        int n = 512;
        int[] px = new int[n * n];
        Random r = new Random(7);
        for (int i = 0; i < px.length; i++) {
            int v = r.nextInt(256);
            px[i] = 0xFF000000 | (v << 16) | (v << 8) | v;
        }
        Bitmap tile = Bitmap.createBitmap(px, n, n, Bitmap.Config.ARGB_8888);
        Paint p = new Paint();
        p.setShader(new BitmapShader(tile, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
        p.setAlpha(28); // ~11%, hanya bila pengguna menyalakan grain
        p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SCREEN));
        cv.drawRect(0, 0, pxW, pxH, p);
        tile.recycle();
    }

    // ---- Teks

    private static StaticLayout layout(CharSequence t, TextPaint p, int width, Layout.Alignment al, float spacing,
                                       boolean rtl, int maxLines) {
        StaticLayout.Builder b = StaticLayout.Builder.obtain(t, 0, t.length(), p, width)
                .setAlignment(al).setLineSpacing(0f, spacing).setIncludePad(false)
                .setTextDirection(rtl ? TextDirectionHeuristics.RTL : TextDirectionHeuristics.FIRSTSTRONG_LTR);
        if (maxLines > 0) b.setMaxLines(maxLines).setEllipsize(TextUtils.TruncateAt.END);
        return b.build();
    }

    private static void drawText(Context c, Canvas cv, Quotes.Quote q, RectF box, int accent, boolean arab, int fontIdx,
                                 float sizePct, boolean showHeader) {
        int width = Math.round(box.width());
        TextPaint head = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        head.setColor(accent);
        head.setTextSize(30);
        head.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        head.setLetterSpacing(0.16f);
        StaticLayout hl = layout(q.header().toUpperCase(Locale.ROOT), head, width, Layout.Alignment.ALIGN_CENTER, 1f,
                false, 1);

        TextPaint src = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        src.setColor(accent);
        src.setTextSize(28);
        src.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        src.setLetterSpacing(0.08f);
        StaticLayout sl = layout(q.source.toUpperCase(Locale.ROOT), src, width, Layout.Alignment.ALIGN_CENTER, 1.1f,
                false, 2);

        float hH = showHeader ? hl.getHeight() : 0;
        float gap = showHeader ? 36f : 12f;
        float avail = box.height() - hH - sl.getHeight() - 2 * gap - 24f;

        TextPaint tr = new TextPaint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG | Paint.LINEAR_TEXT_FLAG);
        tr.setColor(0xFFF4EEE3);
        tr.setShadowLayer(2f, 0f, 1.5f, 0x70000000);
        tr.setTypeface(Fonts.get(c, fontIdx));
        TextPaint ar = new TextPaint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG | Paint.LINEAR_TEXT_FLAG);
        ar.setColor(0xFFF4EEE3);
        ar.setShadowLayer(2f, 0f, 1.5f, 0x70000000);
        ar.setTypeface(Typeface.SERIF);

        StaticLayout trL = null, arL = null;
        boolean useArab = arab;
        for (int attempt = 0; attempt < 2 && trL == null; attempt++) {
            for (float size = (useArab ? 46 : 56) * sizePct; size >= 24 * Math.min(1f, sizePct); size -= 2) {
                tr.setTextSize(size);
                StaticLayout t = layout(q.text, tr, width, Layout.Alignment.ALIGN_CENTER, 1.18f, false, 0);
                StaticLayout a = null;
                float total = t.getHeight();
                if (useArab) {
                    ar.setTextSize(size * 1.22f);
                    a = layout(q.arab, ar, width, Layout.Alignment.ALIGN_CENTER, 1.45f, true, 0);
                    total += a.getHeight() + 34f;
                }
                if (total <= avail) {
                    trL = t;
                    arL = a;
                    break;
                }
            }
            if (trL == null && useArab) useArab = false; // tidak muat dengan Arab: buang Arab
            else if (trL == null) break;
        }
        if (trL == null) { // masih terlalu panjang: ukuran terkecil, dipotong dengan "..."
            tr.setTextSize(26);
            int lines = Math.max(1, (int) (avail / (26 * 1.18f * 1.25f)));
            trL = layout(q.text, tr, width, Layout.Alignment.ALIGN_CENTER, 1.18f, false, lines);
            arL = null;
        }

        float bodyH = trL.getHeight() + (arL != null ? arL.getHeight() + 34f : 0);
        float y = box.top;
        cv.save();
        cv.translate(box.left, y);
        if (showHeader) hl.draw(cv);
        cv.restore();

        float bodyTop = box.top + hH + gap + (avail - bodyH) / 2f;
        cv.save();
        cv.translate(box.left, bodyTop);
        if (arL != null) {
            arL.draw(cv);
            cv.translate(0, arL.getHeight() + 34f);
        }
        trL.draw(cv);
        cv.restore();

        // garis kecil pemisah di atas sumber
        Paint ln = fill(accent);
        ln.setAlpha(150);
        float srcTop = box.bottom - sl.getHeight();
        cv.drawRect(box.centerX() - 40, srcTop - 22, box.centerX() + 40, srcTop - 20, ln);
        cv.save();
        cv.translate(box.left, srcTop);
        sl.draw(cv);
        cv.restore();
    }
}
