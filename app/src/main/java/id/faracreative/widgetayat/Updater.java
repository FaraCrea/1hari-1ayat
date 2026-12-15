package id.faracreative.widgetayat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Logika murni pembaruan dari GitHub Releases (tanpa Android UI): versi, penguraian rilis, sha256. */
final class Updater {
    static final String REPO = "FaraCrea/1hari-1ayat_Release";
    static final String API_LATEST = "https://api.github.com/repos/" + REPO + "/releases/latest";
    static final String REPO_URL = "https://github.com/" + REPO;

    static final class Info {
        String tag = "";
        String version = "";
        String notes = "";
        String apkUrl = "";
        String apkName = "";
        String sha256 = "";
        long size;
    }

    private static final Pattern SHA = Pattern.compile("(?i)sha-?256\\s*[:=]?\\s*`?([0-9a-f]{64})");

    private Updater() {
    }

    /** Bandingkan nomor versi bertitik ("v3.1" vs "3.0.2"). Negatif bila a < b. Bagian bukan angka dianggap 0. */
    static int compare(String a, String b) {
        int[] x = parts(a), y = parts(b);
        int n = Math.max(x.length, y.length);
        for (int i = 0; i < n; i++) {
            int xi = i < x.length ? x[i] : 0, yi = i < y.length ? y[i] : 0;
            if (xi != yi) return xi < yi ? -1 : 1;
        }
        return 0;
    }

    private static int[] parts(String v) {
        String s = v == null ? "" : v.trim();
        if (s.startsWith("v") || s.startsWith("V")) s = s.substring(1);
        String[] p = s.split("[.+ \\-]");
        int[] out = new int[p.length];
        for (int i = 0; i < p.length; i++) {
            try {
                out[i] = Integer.parseInt(p[i].replaceAll("[^0-9]", ""));
            } catch (NumberFormatException e) {
                out[i] = 0;
            }
        }
        return out;
    }

    /** Uraikan JSON "releases/latest" GitHub. Null bila tidak ada APK. */
    static Info parse(String json) throws JSONException {
        JSONObject o = new JSONObject(json);
        Info i = new Info();
        i.tag = o.optString("tag_name", "");
        i.version = i.tag.startsWith("v") || i.tag.startsWith("V") ? i.tag.substring(1) : i.tag;
        i.notes = o.optString("body", "");
        JSONArray assets = o.optJSONArray("assets");
        if (assets != null) {
            for (int k = 0; k < assets.length(); k++) {
                JSONObject a = assets.getJSONObject(k);
                String name = a.optString("name", "");
                if (name.toLowerCase().endsWith(".apk")) {
                    i.apkName = name;
                    i.apkUrl = a.optString("browser_download_url", "");
                    i.size = a.optLong("size", 0);
                    break;
                }
            }
        }
        Matcher m = SHA.matcher(i.notes);
        if (m.find()) i.sha256 = m.group(1).toLowerCase();
        if (i.apkUrl.isEmpty() || i.version.isEmpty()) return null;
        return i;
    }

    /** Catatan rilis tanpa baris sha256, dipotong bila terlalu panjang. */
    static String cleanNotes(String notes) {
        String n = notes.replaceAll("(?im)^.*sha-?256.*$", "").trim();
        return n.length() > 1200 ? n.substring(0, 1200) + "…" : n;
    }

    static String sha256(File f) throws IOException {
        try (FileInputStream in = new FileInputStream(f)) {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[64 * 1024];
            int n;
            while ((n = in.read(buf)) > 0) md.update(buf, 0, n);
            StringBuilder sb = new StringBuilder();
            for (byte b : md.digest()) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IOException(e);
        }
    }
}
