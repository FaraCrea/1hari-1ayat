package id.faracreative.widgetayat;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextDirectionHeuristics;
import android.text.TextPaint;

import java.util.Locale;
import java.util.Random;

/** Menggambar kutipan sebagai gambar siap unggah (Instagram/Threads/Status). */
public final class ShareRenderer {
    /** Empat latar pertama sama dengan 3.x; tiga terakhir baru. */
    public static final String[] BG_NAMES = {"Senja", "Malam", "Lengkung", "Laut", "Zamrud", "Kertas", "Fajar"};
    public static final String[] RATIO_NAMES = {"Feed 4:5", "Story 9:16", "Persegi 1:1"};
    private static final float[] RATIOS = {1.25f, 16f / 9f, 1f};

    public static final class Opts {
        public int bg, ratio, sizePct = 100;
        public boolean arab, header = true, grain, footer = true;
    }

    private ShareRenderer() {}

    /** {warna teks, aksen, teks redup}; latar terang memakai teks gelap. */
    static int[] colors(int bg) {
        switch (bg) {
            case 0: return new int[]{0xFFFFF6EA, 0xFFF6D7A7, 0xCCFFF6EA};
            case 1: return new int[]{0xFFF2EEE3, 0xFFE2B866, 0xB3F2EEE3};
            case 2: return new int[]{0xFF22302A, 0xFF1F6B52, 0xB322302A};
            case 3: return new int[]{0xFFF1FAF8, 0xFFBDE3E0, 0xC0F1FAF8};
            case 4: return new int[]{0xFFF3EFE2, 0xFFE9C77B, 0xC0F3EFE2};
            case 5: return new int[]{0xFF1E2622, 0xFF8A6A1F, 0xB31E2622};
            default: return new int[]{0xFF3A2414, 0xFF9A4F2A, 0xB33A2414};
        }
    }

    public static int height(int w, int ratio) { return Math.round(w * RATIOS[Math.max(0, Math.min(2, ratio))]); }

    public static Bitmap render(Context c, Quotes.Quote q, Opts o, int w) {
        int h = height(w, o.ratio);
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(bmp);
        drawBackground(cv, w, h, o.bg);
        int[] col = colors(o.bg);
        float u = w / 1080f;
        float margin = w * 0.11f;
        float textW = w - margin * 2;

        Typeface serif = Ui.font(c, 4);
        Typeface sans = Ui.font(c, 3);
        Typeface arabFace = Ui.font(c, 5);

        TextPaint head = tp(sans, 26 * u, col[1], true);
        head.setLetterSpacing(0.18f);
        TextPaint src = tp(sans, 27 * u, col[1], true);
        src.setLetterSpacing(0.06f);
        TextPaint foot = tp(sans, 22 * u, col[2], false);
        foot.setLetterSpacing(0.1f);

        boolean arab = o.arab && !q.arab.isEmpty();
        float scale = o.sizePct / 100f;
        float base = 46 * u * scale * (o.ratio == 1 ? 1.06f : 1f);
        float avail = h - margin * 2 - (o.header ? 90 * u : 0) - 120 * u - (o.footer ? 70 * u : 0);

        StaticLayout lArab = null, lText;
        float size = base;
        while (true) {
            TextPaint body = tp(serif, size, col[0], false);
            lText = layout(q.text, body, (int) textW, 1.32f, false);
            float total = lText.getHeight();
            if (arab) {
                TextPaint ap = tp(arabFace, size * 1.35f, col[0], false);
                lArab = layout(q.arab, ap, (int) textW, 1.55f, true);
                total += lArab.getHeight() + 56 * u;
            }
            if (total <= avail || size <= base * 0.38f) break;
            size *= 0.94f;
        }

        float blockH = lText.getHeight() + (arab ? lArab.getHeight() + 56 * u : 0) + 36 * u + 40 * u;
        float top = Math.max(margin + (o.header ? 90 * u : 0), (h - blockH) / 2f - 10 * u);

        if (o.header) {
            String label = q.header().toUpperCase(Locale.ROOT);
            float y = margin + 10 * u;
            cv.drawText(label, (w - head.measureText(label)) / 2f, y + head.getTextSize(), head);
            ornament(cv, w / 2f, y + head.getTextSize() + 34 * u, u, col[1]);
        }

        float y = top;
        if (arab) {
            cv.save();
            cv.translate(margin, y);
            lArab.draw(cv);
            cv.restore();
            y += lArab.getHeight() + 28 * u;
            Paint ln = new Paint(Paint.ANTI_ALIAS_FLAG);
            ln.setColor(col[1]);
            ln.setAlpha(120);
            ln.setStrokeWidth(2 * u);
            cv.drawLine(w / 2f - 60 * u, y, w / 2f + 60 * u, y, ln);
            y += 28 * u;
        }
        cv.save();
        cv.translate(margin, y);
        lText.draw(cv);
        cv.restore();
        y += lText.getHeight() + 40 * u;

        StaticLayout lSrc = layout("— " + q.source, src, (int) textW, 1.2f, false);
        cv.save();
        cv.translate(margin, y);
        lSrc.draw(cv);
        cv.restore();

        if (o.footer) {
            String f = "1 HARI 1 AYAT";
            cv.drawText(f, (w - foot.measureText(f)) / 2f, h - margin * 0.7f, foot);
        }
        if (o.grain) grain(bmp, o.bg);
        return bmp;
    }

    static TextPaint tp(Typeface t, float size, int color, boolean bold) {
        TextPaint p = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        p.setTypeface(bold ? Typeface.create(t, Typeface.BOLD) : t);
        p.setTextSize(size);
        p.setColor(color);
        return p;
    }

    static StaticLayout layout(CharSequence s, TextPaint p, int w, float spacing, boolean rtl) {
        return StaticLayout.Builder.obtain(s, 0, s.length(), p, w)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(0, spacing)
                .setIncludePad(false)
                .setTextDirection(rtl ? TextDirectionHeuristics.RTL : TextDirectionHeuristics.FIRSTSTRONG_LTR)
                .build();
    }

    static void ornament(Canvas cv, float cx, float cy, float u, int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setStrokeWidth(2 * u);
        p.setAlpha(170);
        cv.drawLine(cx - 90 * u, cy, cx - 18 * u, cy, p);
        cv.drawLine(cx + 18 * u, cy, cx + 90 * u, cy, p);
        Path d = new Path();
        d.moveTo(cx, cy - 9 * u);
        d.lineTo(cx + 9 * u, cy);
        d.lineTo(cx, cy + 9 * u);
        d.lineTo(cx - 9 * u, cy);
        d.close();
        p.setAlpha(230);
        cv.drawPath(d, p);
    }

    static void drawBackground(Canvas cv, int w, int h, int bg) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float u = w / 1080f;
        switch (bg) {
            case 0: // Senja
                vgrad(cv, w, h, new int[]{0xFF2B1F3A, 0xFF6E3A4E, 0xFFC97B57, 0xFFE9A86A}, new float[]{0, 0.45f, 0.82f, 1});
                p.setShader(new RadialGradient(w * 0.5f, h * 0.92f, w * 0.7f, 0x66FFD9A0, 0x00FFD9A0, Shader.TileMode.CLAMP));
                cv.drawRect(0, 0, w, h, p);
                break;
            case 1: { // Malam
                vgrad(cv, w, h, new int[]{0xFF070D18, 0xFF0F1B2E, 0xFF182A45}, new float[]{0, 0.6f, 1});
                Random r = new Random(7);
                Paint s = new Paint(Paint.ANTI_ALIAS_FLAG);
                for (int i = 0; i < 140; i++) {
                    s.setColor(0xFFFFFFFF);
                    s.setAlpha(40 + r.nextInt(150));
                    cv.drawCircle(r.nextFloat() * w, r.nextFloat() * h * 0.75f, (0.8f + r.nextFloat() * 2.2f) * u, s);
                }
                Paint m = new Paint(Paint.ANTI_ALIAS_FLAG);
                m.setColor(0xFFE9D6A6);
                float mx = w * 0.8f, my = h * 0.13f, mr = 46 * u;
                cv.drawCircle(mx, my, mr, m);
                m.setColor(0xFF0B1424);
                cv.drawCircle(mx + mr * 0.42f, my - mr * 0.18f, mr * 0.88f, m);
                break;
            }
            case 2: { // Lengkung
                cv.drawColor(0xFFF1E8D6);
                RectF arch = new RectF(w * 0.07f, h * 0.06f, w * 0.93f, h * 0.94f);
                Path a = archPath(arch);
                p.setColor(0xFFFAF5EA);
                cv.drawPath(a, p);
                Paint st = new Paint(Paint.ANTI_ALIAS_FLAG);
                st.setStyle(Paint.Style.STROKE);
                st.setStrokeWidth(4 * u);
                st.setColor(0xFF1F6B52);
                st.setAlpha(150);
                cv.drawPath(a, st);
                RectF in = new RectF(arch.left + 18 * u, arch.top + 18 * u, arch.right - 18 * u, arch.bottom - 18 * u);
                st.setStrokeWidth(1.5f * u);
                st.setAlpha(110);
                cv.drawPath(archPath(in), st);
                break;
            }
            case 3: // Laut
                vgrad(cv, w, h, new int[]{0xFF0B2F3C, 0xFF12505E, 0xFF1C6E7A, 0xFF2D8A8C}, new float[]{0, 0.4f, 0.75f, 1});
                Paint wv = new Paint(Paint.ANTI_ALIAS_FLAG);
                wv.setStyle(Paint.Style.STROKE);
                wv.setStrokeWidth(2 * u);
                for (int i = 0; i < 6; i++) {
                    wv.setColor(0xFFFFFFFF);
                    wv.setAlpha(18 + i * 6);
                    Path pw = new Path();
                    float by = h * (0.78f + i * 0.04f);
                    pw.moveTo(0, by);
                    for (int x = 0; x <= w; x += (int) (60 * u)) pw.lineTo(x, by + (float) Math.sin(x / (90 * u) + i) * 12 * u);
                    cv.drawPath(pw, wv);
                }
                break;
            case 4: { // Zamrud
                vgrad(cv, w, h, new int[]{0xFF0B231C, 0xFF123B2F, 0xFF1F6B52}, new float[]{0, 0.55f, 1});
                Paint g = new Paint(Paint.ANTI_ALIAS_FLAG);
                g.setStyle(Paint.Style.STROKE);
                g.setStrokeWidth(1.6f * u);
                g.setColor(0xFFE9C77B);
                g.setAlpha(26);
                float step = 120 * u;
                for (float yy = -step; yy < h + step; yy += step) {
                    for (float xx = -step; xx < w + step; xx += step) {
                        star(cv, xx + ((int) (yy / step) % 2 == 0 ? 0 : step / 2), yy, step * 0.38f, g);
                    }
                }
                Paint fr = new Paint(Paint.ANTI_ALIAS_FLAG);
                fr.setStyle(Paint.Style.STROKE);
                fr.setStrokeWidth(3 * u);
                fr.setColor(0xFFE9C77B);
                fr.setAlpha(120);
                cv.drawRoundRect(new RectF(w * 0.05f, w * 0.05f, w * 0.95f, h - w * 0.05f), 28 * u, 28 * u, fr);
                break;
            }
            case 5: { // Kertas
                cv.drawColor(0xFFF7F4EC);
                Paint fr = new Paint(Paint.ANTI_ALIAS_FLAG);
                fr.setStyle(Paint.Style.STROKE);
                fr.setColor(0xFFB08A3A);
                fr.setStrokeWidth(3 * u);
                cv.drawRect(w * 0.05f, w * 0.05f, w * 0.95f, h - w * 0.05f, fr);
                fr.setStrokeWidth(1.2f * u);
                cv.drawRect(w * 0.065f, w * 0.065f, w * 0.935f, h - w * 0.065f, fr);
                break;
            }
            default: // Fajar
                vgrad(cv, w, h, new int[]{0xFFFFF1DE, 0xFFFBD9B5, 0xFFF2B892}, new float[]{0, 0.6f, 1});
                p.setShader(new RadialGradient(w * 0.5f, h * 0.0f, w * 0.9f, 0x80FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
                cv.drawRect(0, 0, w, h, p);
        }
    }

    static Path archPath(RectF r) {
        Path a = new Path();
        float rad = r.width() / 2f;
        a.moveTo(r.left, r.bottom);
        a.lineTo(r.left, r.top + rad);
        a.arcTo(new RectF(r.left, r.top, r.right, r.top + rad * 2), 180, 180);
        a.lineTo(r.right, r.bottom);
        a.close();
        return a;
    }

    static void star(Canvas cv, float cx, float cy, float r, Paint p) {
        Path s = new Path();
        for (int i = 0; i < 16; i++) {
            double ang = Math.PI * 2 * i / 16 - Math.PI / 2;
            float rr = i % 2 == 0 ? r : r * 0.62f;
            float x = cx + (float) Math.cos(ang) * rr, y = cy + (float) Math.sin(ang) * rr;
            if (i == 0) s.moveTo(x, y); else s.lineTo(x, y);
        }
        s.close();
        cv.drawPath(s, p);
    }

    static void vgrad(Canvas cv, int w, int h, int[] colors, float[] pos) {
        Paint p = new Paint();
        p.setShader(new LinearGradient(0, 0, 0, h, colors, pos, Shader.TileMode.CLAMP));
        cv.drawRect(0, 0, w, h, p);
    }

    static void grain(Bitmap b, int bg) {
        Canvas cv = new Canvas(b);
        Paint p = new Paint();
        Random r = new Random(11);
        boolean light = bg == 2 || bg == 5 || bg == 6;
        int n = b.getWidth() * b.getHeight() / 90;
        float s = Math.max(1f, b.getWidth() / 1080f * 1.6f);
        for (int i = 0; i < n; i++) {
            p.setColor(light ? 0xFF000000 : 0xFFFFFFFF);
            p.setAlpha(6 + r.nextInt(14));
            float x = r.nextInt(b.getWidth()), y = r.nextInt(b.getHeight());
            cv.drawRect(x, y, x + s, y + s, p);
        }
    }
}
