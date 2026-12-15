package id.faracreative.widgetayat;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Cadangan sebagai teks JSON. Versi 2 sama bentuknya dengan versi 1 (3.x), jadi cadangan lama tetap bisa
 * dipulihkan, dan cadangan baru tetap bisa dibaca aplikasi 3.x.
 */
public final class Backup {
    private static final Set<String> SKIP = new HashSet<>(Arrays.asList(
            "seen", "first_run_done", "last_index", "last_ms", "last_day", "last_update_check"));
    private static final Set<String> SETS = new HashSet<>(Arrays.asList("favs", "hidden", "blocked_tags"));

    private Backup() {}

    /** Kunci tampilan per widget (w123_ap_...) tidak dibawa karena nomor widget berbeda di HP lain. */
    private static boolean skip(String k) {
        return SKIP.contains(k) || SETS.contains(k) || k.matches("w\\d+_.*");
    }

    public static String export(Context c) throws JSONException {
        JSONObject o = new JSONObject();
        o.put("app", "widgetayat");
        o.put("version", 2);
        o.put("favs", arr(Prefs.set(c, "favs")));
        o.put("hidden", arr(Prefs.set(c, "hidden")));
        o.put("blocked_tags", arr(Prefs.set(c, "blocked_tags")));
        JSONObject p = new JSONObject();
        for (Map.Entry<String, ?> e : new java.util.TreeMap<>(Prefs.p(c).getAll()).entrySet()) {
            String k = e.getKey();
            Object v = e.getValue();
            if (skip(k)) continue;
            if (v instanceof Boolean) p.put("b:" + k, v);
            else if (v instanceof Integer) p.put("i:" + k, v);
            else if (v instanceof Long) p.put("l:" + k, v);
            else if (v instanceof String) p.put("s:" + k, v);
        }
        o.put("prefs", p);
        return o.toString(1);
    }

    private static JSONArray arr(Set<String> s) {
        JSONArray a = new JSONArray();
        for (String x : new TreeSet<>(s)) a.put(x);
        return a;
    }

    private static HashSet<String> toSet(JSONArray a) throws JSONException {
        HashSet<String> s = new HashSet<>();
        if (a != null) for (int i = 0; i < a.length(); i++) s.add(a.getString(i));
        return s;
    }

    /** Memulihkan cadangan; favorit dan yang disembunyikan digabung, pengaturan lain ditimpa. */
    public static String importFrom(Context c, String text) {
        JSONObject o;
        try {
            o = new JSONObject(text.trim());
        } catch (JSONException e) {
            throw new IllegalArgumentException("Teks bukan cadangan yang valid.");
        }
        if (!"widgetayat".equals(o.optString("app")) || o.optInt("version", 0) < 1)
            throw new IllegalArgumentException("Bukan cadangan aplikasi ini.");
        try {
            HashSet<String> favs = Prefs.set(c, "favs");
            favs.addAll(toSet(o.optJSONArray("favs")));
            HashSet<String> hidden = Prefs.set(c, "hidden");
            hidden.addAll(toSet(o.optJSONArray("hidden")));
            SharedPreferences.Editor e = Prefs.p(c).edit();
            e.putStringSet("favs", favs).putStringSet("hidden", hidden)
                    .putStringSet("blocked_tags", toSet(o.optJSONArray("blocked_tags")));
            int n = 0;
            JSONObject p = o.optJSONObject("prefs");
            if (p != null) {
                for (Iterator<String> it = p.keys(); it.hasNext(); ) {
                    String k = it.next();
                    if (k.length() < 3 || k.charAt(1) != ':') continue;
                    String name = k.substring(2);
                    if (skip(name)) continue;
                    switch (k.charAt(0)) {
                        case 'b': e.putBoolean(name, p.getBoolean(k)); break;
                        case 'i': e.putInt(name, p.getInt(k)); break;
                        case 'l': e.putLong(name, p.getLong(k)); break;
                        case 's': e.putString(name, p.getString(k)); break;
                        default: continue;
                    }
                    n++;
                }
            }
            e.apply();
            return favs.size() + " favorit, " + hidden.size() + " disembunyikan, " + n + " pengaturan dipulihkan.";
        } catch (JSONException ex) {
            throw new IllegalArgumentException("Cadangan rusak: " + ex.getMessage());
        }
    }
}
