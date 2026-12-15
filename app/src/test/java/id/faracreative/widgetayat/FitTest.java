package id.faracreative.widgetayat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class FitTest {
    private static final int W = 300, H = 200;

    @Test
    public void capacityGrowsWithWidgetSize() {
        assertTrue(Fit.capacity(300, 320, 10, 10, 15) > Fit.capacity(300, 200, 10, 10, 15));
        assertTrue(Fit.capacity(360, 200, 10, 10, 15) > Fit.capacity(250, 200, 10, 10, 15));
    }

    @Test
    public void largerFontHoldsLess() {
        assertTrue(Fit.capacity(W, H, 10, 10, 13) > Fit.capacity(W, H, 10, 10, 22));
    }

    @Test
    public void hiddenTagAndSourceFreeUpSpace() {
        assertTrue(Fit.bodyHeight(H, 0, 0) > Fit.bodyHeight(H, 10, 10));
        assertTrue(Fit.capacity(W, H, 0, 0, 15) > Fit.capacity(W, H, 10, 10, 15));
        assertEquals(H - 2 * Fit.PAD, Fit.bodyHeight(H, 0, 0), 0.001f);
    }

    @Test
    public void capacityTextFillsExactlyAtMostTheAvailableHeight() {
        int sp = 15;
        int cap = Fit.capacity(W, H, 10, 10, sp);
        assertTrue(Fit.height(cap, 0, sp, Fit.bodyWidth(W)) <= Fit.bodyHeight(H, 10, 10));
    }

    @Test
    public void maxLinesDependsOnFixedSizeOnly() {
        int small = Fit.maxLines(0, W, H, 13, 10, 10);
        int big = Fit.maxLines(0, W, H, 24, 10, 10);
        assertTrue(small > big);
        assertEquals(small, Fit.maxLines(0, W, H, 13, 10, 10)); // deterministik: tidak bergantung panjang teks
    }

    @Test
    public void arabicTakesSpaceFromTranslation() {
        int without = Fit.maxLines(0, W, 320, 15, 10, 10);
        int with = Fit.maxLines(120, W, 320, 15, 10, 10);
        assertTrue(with < without);
        assertTrue(with >= 1);
    }

    @Test
    public void maxLinesIsAtLeastOne() {
        assertEquals(1, Fit.maxLines(0, 100, 40, 20, 10, 10));
    }
}
