package com.buildmycar.app.photo;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.FutureTarget;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.util.concurrent.ExecutionException;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okio.BufferedSink;

/**
 * Foto del dispositivo lista para enviar: reducida, derecha y en JPEG, sea cual sea su formato. La copia no lleva los
 * datos ocultos del original, como el lugar donde se hizo. Se prepara al enviarla, fuera del hilo de la pantalla.
 */
final class PhotoUpload extends RequestBody {

    private static final int MAX_SIDE = 2048;
    private static final int QUALITY = 90;
    private static final MediaType JPEG = MediaType.get("image/jpeg");

    private final Context context;
    private final Uri uri;

    private PhotoUpload(Context context, Uri uri) {
        this.context = context;
        this.uri = uri;
    }

    static MultipartBody form(Context context, Uri uri, Photo photo) {
        return new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("stage", photo.stage().name())
                .addFormDataPart("takenOn", photo.takenOn().toString())
                .addFormDataPart("file", "foto.jpg", new PhotoUpload(context, uri))
                .build();
    }

    @Override
    public MediaType contentType() {
        return JPEG;
    }

    @Override
    public void writeTo(@NonNull BufferedSink sink) throws IOException {
        FutureTarget<Bitmap> target = Glide.with(context).asBitmap().load(uri)
                .diskCacheStrategy(DiskCacheStrategy.NONE)
                .disallowHardwareConfig()
                .centerInside()
                .submit(MAX_SIDE, MAX_SIDE);
        try {
            target.get().compress(Bitmap.CompressFormat.JPEG, QUALITY, sink.outputStream());
        } catch (ExecutionException ex) {
            throw new UnreadablePhotoException(ex);
        } catch (InterruptedException ex) {
            throw new InterruptedIOException();
        } finally {
            Glide.with(context).clear(target);
        }
    }
}
