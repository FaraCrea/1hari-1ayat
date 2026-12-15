package id.faracreative.widgetayat;

/**
 * Perhitungan murni (tanpa Android) untuk widget: ukuran huruf TETAP sesuai pilihan pengguna; teks yang terlalu
 * panjang dipotong dengan "…" (pengguna cukup memperbesar widget). Perhitungan ini dipakai untuk memilih kutipan yang
 * muat dan menentukan jumlah baris maksimum. Satuan dp/sp. Lebar rata-rata satu huruf = {@link #CHAR_EM} x ukuran huruf.
 */
final class Fit {
    static final float PAD = 16f;       // padding widget, tiap sisi
    static final float CHAR_EM = 0.52f; // lebar rata-rata huruf Latin (diperkirakan, sedikit berlebih agar aman)
    static final float AR_CHAR_EM = 0.50f;
    static final float LINE = 1.42f;    // tinggi baris Latin
    static final float AR_LINE = 1.75f; // tinggi baris Arab (harakat butuh ruang)
    static final float AR_SCALE = 1.15f;
    static final int SOURCE_LINES = 2;
    static final float WRAP_LOSS = 1.08f; // pemborosan akibat pemenggalan kata

    private Fit() {
    }

    /** Tinggi area isi. {@code tagSp}/{@code srcSp} = 0 berarti elemen itu disembunyikan (tidak memakan ruang). */
    static float bodyHeight(float hDp, int tagSp, int srcSp) {
        float h = hDp - 2 * PAD;
        if (tagSp > 0) h -= tagSp * 1.3f + 8f;
        if (srcSp > 0) h -= srcSp * 1.35f * SOURCE_LINES + 8f;
        return h;
    }

    static float bodyWidth(float wDp) {
        return wDp - 2 * PAD;
    }

    private static float latinHeight(int chars, float sp, float bodyW) {
        float perLine = Math.max(6f, bodyW / (sp * CHAR_EM));
        int lines = (int) Math.ceil(chars * WRAP_LOSS / perLine);
        return Math.max(1, lines) * sp * LINE;
    }

    private static float arabHeight(int chars, float sp, float bodyW) {
        float ar = sp * AR_SCALE;
        float perLine = Math.max(6f, bodyW / (ar * AR_CHAR_EM));
        int lines = (int) Math.ceil(chars * WRAP_LOSS / perLine);
        return Math.max(1, lines) * ar * AR_LINE;
    }

    /** Tinggi total teks (Arab opsional + terjemah) pada ukuran sp. */
    static float height(int textChars, int arChars, float sp, float bodyW) {
        float h = latinHeight(textChars, sp, bodyW);
        if (arChars > 0) h += arabHeight(arChars, sp, bodyW) + 8f;
        return h;
    }

    /** Jumlah baris terjemah yang boleh ditampilkan pada ukuran sp (sisa ruang setelah Arab), minimal 1. */
    static int maxLines(int arChars, float wDp, float hDp, int sp, int tagSp, int srcSp) {
        float bw = bodyWidth(wDp), bh = bodyHeight(hDp, tagSp, srcSp);
        if (arChars > 0) bh -= arabHeight(arChars, sp, bw) + 8f;
        return Math.max(1, (int) Math.floor(bh / (sp * LINE)));
    }

    /** Berat maksimum ("karakter Latin") yang muat utuh pada ukuran sp. Dipakai memilih kutipan. */
    static int capacity(float wDp, float hDp, int tagSp, int srcSp, int sp) {
        float bw = bodyWidth(wDp), bh = bodyHeight(hDp, tagSp, srcSp);
        float perLine = Math.max(6f, bw / (sp * CHAR_EM));
        int lines = Math.max(1, (int) Math.floor(bh / (sp * LINE)));
        return Math.max(20, (int) (lines * perLine / WRAP_LOSS));
    }
}
