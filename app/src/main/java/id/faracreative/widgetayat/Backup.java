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

/** Ekspor/impor favorit, kutipan disembunyikan, tema dimatikan, dan pengaturan sebagai teks JSON. */
final class Backup {
    private static final String APP = "widgetayat";
    private static final Set<String> SKIP = new HashSet<>(Arrays.asList(
            "seen", "last_index", "last_ms", "last_day", "last_update_check", "first_run_done"));

    private Backup() {
    }

    static String export(Context c) {
        try {
            SharedPreferences p = Settings.p(c);
            JSONObject o = new JSONObject();
            o.put("app", APP);
            o.put("version", 1);
            o.put("favs", new JSONArray(Settings.favs(c)));
            o.put("hidden", new JSONArray(Settings.hidden(c)));
            o.put("blocked_tags", new JSONArray(Settings.blockedTags(c)));
            JSONObject prefs = new JSONObject();
            for (Map.Entry<String, ?> e : p.getAll().entrySet()) {
                String k = e.getKey();
                Object v = e.getValue();
                if (SKIP.contains(k) || v instanceof Set) continue;
                if (v instanceof Boolean) prefs.put("b:" + k, v);
                else if (v instanceof Integer) prefs.put("i:" + k, v);
                else if (v instanceof Long) prefs.put("l:" + k, v);
                else if (v instanceof String) prefs.put("s:" + k, v);
            }
            o.put("prefs", prefs);
            return o.toString(2);
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Set<String> toSet(JSONArray a) throws JSONException {
        Set<String> s = new HashSet<>();
        if (a != null) for (int i = 0; i < a.length(); i++) s.add(a.getString(i));
        return s;
    }

    /** Terapkan cadangan. Favorit dan disembunyikan digabung; pengaturan lain ditimpa. Mengembalikan ringkasan. */
    static String importFrom(Context c, String text) {
        try {
            JSONObject o = new JSONObject(text.trim());
            if (!APP.equals(o.optString("app")) || o.optInt("version", 0) < 1) {
                throw new IllegalArgumentException("Bukan cadangan aplikasi ini.");
            }
            Set<String> favs = Settings.favs(c);
            favs.addAll(toSet(o.optJSONArray("favs")));
            Set<String> hidden = Settings.hidden(c);
            hidden.addAll(toSet(o.optJSONArray("hidden")));
            SharedPreferences.Editor e = Settings.p(c).edit();
            e.putStringSet("favs", favs).putStringSet("hidden", hidden)
                    .putStringSet("blocked_tags", toSet(o.optJSONArray("blocked_tags")));
            JSONObject prefs = o.optJSONObject("prefs");
            int n = 0;
            if (prefs != null) {
                Iterator<String> it = prefs.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    if (k.length() < 3 || k.charAt(1) != ':') continue;
                    String name = k.substring(2);
                    if (SKIP.contains(name)) continue;
                    switch (k.charAt(0)) {
                        case 'b':
                            e.putBoolean(name, prefs.getBoolean(k));
                            break;
                        case 'i':
                            e.putInt(name, prefs.getInt(k));
                            break;
                        case 'l':
                            e.putLong(name, prefs.getLong(k));
                            break;
                        case 's':
                            e.putString(name, prefs.getString(k));
                            break;
                        default:
                            continue;
                    }
                    n++;
                }
            }
            e.apply();
            return favs.size() + " favorit, " + hidden.size() + " disembunyikan, " + n + " pengaturan dipulihkan.";
        } catch (JSONException ex) {
            throw new IllegalArgumentException("Teks bukan cadangan yang valid.");
        }
    }
}
