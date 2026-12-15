package id.faracreative.widgetayat;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

/**
 * Penyedia berkas minimal tanpa library tambahan: hanya melayani cacheDir/share/* (gambar kartu) dan
 * cacheDir/update/* (APK pembaruan) lewat content://{authority}/{share|update}/{nama}. Tidak diekspor;
 * akses diberikan per-URI lewat FLAG_GRANT_READ_URI_PERMISSION.
 */
public class FileShareProvider extends ContentProvider {
    static final String AUTHORITY = "id.faracreative.widgetayat.files";

    static Uri uriFor(String dir, String name) {
        return Uri.parse("content://" + AUTHORITY + "/" + dir + "/" + name);
    }

    private File resolve(Uri uri) throws FileNotFoundException {
        java.util.List<String> seg = uri.getPathSegments();
        if (seg.size() != 2 || !(seg.get(0).equals("share") || seg.get(0).equals("update"))) {
            throw new FileNotFoundException("jalur tidak dikenal");
        }
        String name = seg.get(1);
        if (name.contains("/") || name.contains("\\") || name.startsWith(".")) throw new FileNotFoundException("nama");
        File dir = new File(getContext().getCacheDir(), seg.get(0));
        File f = new File(dir, name);
        try {
            if (!f.getCanonicalPath().startsWith(dir.getCanonicalPath() + File.separator)) {
                throw new FileNotFoundException("di luar folder");
            }
        } catch (IOException e) {
            throw new FileNotFoundException("jalur");
        }
        if (!f.isFile()) throw new FileNotFoundException("tidak ada");
        return f;
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        return ParcelFileDescriptor.open(resolve(uri), ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        try {
            File f = resolve(uri);
            MatrixCursor c = new MatrixCursor(new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE});
            c.addRow(new Object[]{f.getName(), f.length()});
            return c;
        } catch (FileNotFoundException e) {
            return null;
        }
    }

    @Override
    public String getType(Uri uri) {
        String p = uri.getLastPathSegment();
        if (p == null) return null;
        if (p.endsWith(".png")) return "image/png";
        if (p.endsWith(".jpg")) return "image/jpeg";
        if (p.endsWith(".apk")) return "application/vnd.android.package-archive";
        return "application/octet-stream";
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException();
    }
}
