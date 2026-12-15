package id.faracreative.widgetayat;

/** Aturan murni (tanpa Android) kapan kutipan harus diganti. Diuji di src/test. */
final class Trigger {
    static final int SCREEN_ON = 0;
    static final int UNLOCK = 1;
    static final int HOURS = 2;
    static final int DAILY = 3;

    /** Asal pemicu. */
    static final int SRC_EVENT = 0;   // layar menyala / kunci dibuka (dari service)
    static final int SRC_ALARM = 1;   // alarm berkala
    static final int SRC_UPDATE = 2;  // widget dipasang / launcher memuat ulang

    static final long DEBOUNCE_MS = 1500;
    static final long BACKUP_MS = 3L * 3600_000L;

    private Trigger() {
    }

    /** {@code quiet}: sedang jam tenang, tidak ada pergantian otomatis (kecuali belum pernah ada kutipan). */
    static boolean shouldChange(int mode, int hours, long lastMs, long nowMs, int lastDay, int today, int source,
                                boolean quiet) {
        if (lastMs == 0) return true;
        if (quiet) return false;
        if (nowMs < lastMs) return true; // jam sistem mundur
        switch (mode) {
            case SCREEN_ON:
            case UNLOCK:
                if (source == SRC_EVENT) return nowMs - lastMs >= DEBOUNCE_MS;
                if (source == SRC_ALARM) return nowMs - lastMs >= BACKUP_MS; // cadangan bila service mati
                return false;
            case HOURS:
                return nowMs - lastMs >= hours * 3600_000L;
            case DAILY:
                return lastDay != today;
            default:
                return false;
        }
    }
}
