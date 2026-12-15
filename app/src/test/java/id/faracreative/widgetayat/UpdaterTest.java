package id.faracreative.widgetayat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class UpdaterTest {
    @Test
    public void compareVersions() {
        assertTrue(Updater.compare("3.1", "3.0") > 0);
        assertTrue(Updater.compare("v3.0", "3.0") == 0);
        assertTrue(Updater.compare("3.0", "3.0.1") < 0);
        assertTrue(Updater.compare("3.10", "3.9") > 0);
        assertTrue(Updater.compare("4", "3.99.99") > 0);
        assertTrue(Updater.compare("3.0.0", "3.0") == 0);
        assertTrue(Updater.compare("", "0") == 0);
    }

    private static final String SHA = "a".repeat(64);

    private static String release(String tag, String body, String assets) {
        return "{\"tag_name\":\"" + tag + "\",\"body\":" + org.json.JSONObject.quote(body) + ",\"assets\":" + assets + "}";
    }

    @Test
    public void parseReleaseWithApkAndSha() throws Exception {
        String json = release("v3.1", "Perbaikan.\nSHA256: " + SHA,
                "[{\"name\":\"notes.txt\",\"browser_download_url\":\"https://x/n\"},"
                        + "{\"name\":\"App-3.1.apk\",\"browser_download_url\":\"https://x/a.apk\",\"size\":1234}]");
        Updater.Info i = Updater.parse(json);
        assertEquals("3.1", i.version);
        assertEquals("https://x/a.apk", i.apkUrl);
        assertEquals(1234, i.size);
        assertEquals(SHA, i.sha256);
        assertTrue(i.notes.startsWith("Perbaikan."));
    }

    @Test
    public void parseWithoutShaGivesEmptyShaSoUpdateIsRefused() throws Exception {
        Updater.Info i = Updater.parse(release("v3.1", "tanpa hash",
                "[{\"name\":\"a.apk\",\"browser_download_url\":\"https://x/a.apk\"}]"));
        assertEquals("", i.sha256);
    }

    @Test
    public void releaseWithoutApkIsIgnored() throws Exception {
        assertNull(Updater.parse(release("v3.1", "x", "[]")));
    }

    @Test
    public void cleanNotesDropsShaLine() {
        assertEquals("Perbaikan.", Updater.cleanNotes("Perbaikan.\nSHA256: " + SHA));
    }
}
