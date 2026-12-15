package id.faracreative.widgetayat;

import android.content.BroadcastReceiver;

/** Menjalankan kerja receiver di utas latar dengan goAsync agar tidak memblokir utas utama. */
final class PendingWork {
    private PendingWork() {}

    static void run(BroadcastReceiver r, Runnable work) {
        BroadcastReceiver.PendingResult pr = r.goAsync();
        new Thread(() -> {
            try { work.run(); } finally { if (pr != null) pr.finish(); }
        }, "widget-work").start();
    }
}
