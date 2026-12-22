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
        c.addView(Ui.caption(this, "Perubahan langsung terlihat di widget. Berlaku untuk semua widget, kecuali yang diatur sendiri lewat tekan lama widget → Setelan."));
        c.addView(AppearanceUi.build(this, 0, null), Ui.lp(this, 12));
        c.addView(Ui.button(this, "Kembalikan tampilan awal", 2, v -> Ui.dialog(this).setTitle("Kembalikan tampilan awal?")
                .setMessage("Warna, huruf, ukuran, dan pilihan lain kembali seperti saat aplikasi baru dipasang.")
                .setPositiveButton("Kembalikan", (d, w) -> { new Appearance().save(this, 0); Widgets.updateAll(this); Engine.apply(this); recreate(); })
                .setNegativeButton("Batal", null).show()), Ui.lp(this, 20));
    }
}
