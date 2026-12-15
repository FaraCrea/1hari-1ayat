package id.faracreative.widgetayat;

import android.app.Activity;
import android.os.Bundle;
import android.widget.LinearLayout;

/** Tampilan bawaan semua widget. */
public class AppearanceActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        Ui.theme(this);
        super.onCreate(b);
        LinearLayout c = Ui.page(this, "Tampilan widget");
        c.addView(Ui.caption(this, "Berlaku untuk widget yang belum diatur sendiri. Untuk satu widget saja: tekan lama widget → Setelan."));
        c.addView(AppearanceUi.build(this, 0, null), Ui.lp(this, 12));
    }
}
