package com.buildmycar.app.video;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;

/** Deja un vídeo en la galería del móvil, en la carpeta Movies/BuildMyCar. */
final class VideoGallery {

    private static final String FOLDER = "BuildMyCar";

    private VideoGallery() {
    }

    /** Antes de Android 10 hacía falta permiso para guardar en la galería. */
    static boolean needsPermission() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.Q;
    }

    static Uri save(Context context, File video) throws IOException {
        ContentResolver resolver = context.getContentResolver();
        String name = "BuildMyCar-" + System.currentTimeMillis() + ".mp4";
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
        values.put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4");
        if (needsPermission()) {
            File folder = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), FOLDER);
            Files.createDirectories(folder.toPath());
            values.put(MediaStore.MediaColumns.DATA, new File(folder, name).getPath());
        } else {
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/" + FOLDER);
            values.put(MediaStore.MediaColumns.IS_PENDING, 1);
        }
        Uri uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values);
        if (uri == null) {
            throw new IOException("La galería no admite el vídeo");
        }
        try (OutputStream output = resolver.openOutputStream(uri)) {
            Files.copy(video.toPath(), output);
        } catch (IOException | RuntimeException ex) {
            resolver.delete(uri, null, null);
            throw ex;
        }
        if (needsPermission()) {
            // En esas versiones, la galería no mira la duración ni el tamaño hasta que se le pide.
            String path = values.getAsString(MediaStore.MediaColumns.DATA);
            MediaScannerConnection.scanFile(context, new String[] {path}, null, null);
        } else {
            ContentValues ready = new ContentValues();
            ready.put(MediaStore.MediaColumns.IS_PENDING, 0);
            resolver.update(uri, ready, null, null);
        }
        return uri;
    }
}
