package id.faracreative.widgetayat;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Sambutan saat pertama dibuka. */
public class WelcomeActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        Ui.theme(this);
        super.onCreate(b);
        Ui.Pal p = Ui.pal(this);
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        sv.setBackgroundColor(p.bg);
        LinearLayout c = Ui.vbox(this);
        c.setGravity(Gravity.CENTER_HORIZONTAL);
        c.setPadding(Ui.dp(this, 28), Ui.dp(this, 48), Ui.dp(this, 28), Ui.dp(this, 32));
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.mipmap.ic_launcher);
        c.addView(logo, new LinearLayout.LayoutParams(Ui.dp(this, 96), Ui.dp(this, 96)));
        TextView salam = Ui.text(this, "السَّلَامُ عَلَيْكُمْ", 26, p.accent, false);
        salam.setTypeface(Ui.font(this, 5));
        salam.setGravity(Gravity.CENTER);
        c.addView(salam, Ui.lp(this, 18));
        TextView t = Ui.title(this, "Satu ayat, satu hadis,\nsetiap kali membuka HP", 25);
        t.setGravity(Gravity.CENTER);
        c.addView(t, Ui.lp(this, 10));
        c.addView(point(R.drawable.ic_widget, "Widget di layar utama", "Berganti otomatis saat layar menyala, tiap beberapa jam, atau tiap hari."), Ui.lp(this, 26));
        c.addView(point(R.drawable.ic_check, "Bersumber jelas", "Terjemah Kemenag RI dan hadis sahih yang dicocokkan ke kitab aslinya. Setiap kutipan mencantumkan sumbernya."), Ui.lp(this, 14));
        c.addView(point(R.drawable.ic_share, "Siap dibagikan", "Jadikan gambar untuk Feed, Story, atau Status dalam satu ketukan."), Ui.lp(this, 14));
        android.view.View space = new android.view.View(this);
        c.addView(space, new LinearLayout.LayoutParams(1, 0, 1));
        TextView start = Ui.button(this, "Mulai", 0, v -> {
            if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
            } else finish();
        });
        c.addView(start, Ui.lp(this, 28));
        c.addView(Ui.button(this, "Lihat cara pakai", 2, v -> { startActivity(new Intent(this, HelpActivity.class)); finish(); }), Ui.lp(this, 6));
        sv.addView(c);
        setContentView(sv);
    }

    private LinearLayout point(int icon, String title, String body) {
        Ui.Pal p = Ui.pal(this);
        LinearLayout r = Ui.hbox(this);
        r.setGravity(Gravity.TOP);
        ImageView iv = new ImageView(this);
        iv.setImageResource(icon);
        iv.setImageTintList(android.content.res.ColorStateList.valueOf(p.accent));
        iv.setBackground(Ui.round(p.soft, 14, this));
        int pad = Ui.dp(this, 10);
        iv.setPadding(pad, pad, pad, pad);
        r.addView(iv, new LinearLayout.LayoutParams(Ui.dp(this, 44), Ui.dp(this, 44)));
        LinearLayout col = Ui.vbox(this);
        col.addView(Ui.text(this, title, 16, p.text, true));
        col.addView(Ui.body(this, body), Ui.lp(this, 2));
        r.addView(col, Ui.weight(1, 14, this));
        return r;
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] res) {
        finish();
    }
}
