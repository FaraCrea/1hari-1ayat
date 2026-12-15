package id.faracreative.widgetayat;

import android.content.Context;
import android.graphics.Typeface;

/** Huruf pilihan: sistem (sans), serif sistem, dan tiga huruf bawaan app (res/font, lisensi OFL). */
final class Fonts {
    private static final Typeface[] CACHE = new Typeface[Appearance.FONT_NAMES.length];

    private Fonts() {
    }

    static synchronized Typeface get(Context c, int idx) {
        int i = Appearance.clamp(idx, 0, CACHE.length - 1);
        if (CACHE[i] == null) {
            try {
                switch (i) {
                    case 0:
                        CACHE[i] = Typeface.SANS_SERIF;
                        break;
                    case 1:
                        CACHE[i] = Typeface.SERIF;
                        break;
                    case 2:
                        CACHE[i] = c.getResources().getFont(R.font.lora);
                        break;
                    case 3:
                        CACHE[i] = c.getResources().getFont(R.font.nunito_sans);
                        break;
                    default:
                        CACHE[i] = c.getResources().getFont(R.font.literata);
                }
            } catch (RuntimeException e) {
                CACHE[i] = Typeface.SERIF;
            }
        }
        return CACHE[i];
    }

    static Typeface[] all(Context c) {
        Typeface[] t = new Typeface[CACHE.length];
        for (int i = 0; i < t.length; i++) t[i] = get(c, i);
        return t;
    }
}
