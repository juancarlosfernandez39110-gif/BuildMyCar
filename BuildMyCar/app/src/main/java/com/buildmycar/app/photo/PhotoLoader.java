package com.buildmycar.app.photo;

import android.content.Context;
import android.graphics.Bitmap;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import com.buildmycar.app.BuildMyCarApp;
import com.buildmycar.app.session.SessionStore;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.load.model.LazyHeaders;
import com.bumptech.glide.request.FutureTarget;

import java.util.concurrent.ExecutionException;

/** Descarga las fotos de la API con la sesión del usuario y las guarda en caché. */
public final class PhotoLoader {

    /** Tamaños que ofrece la API. */
    public static final String IMAGE = "image";
    public static final String THUMBNAIL = "thumbnail";

    private final String apiUrl;
    private final SessionStore session;

    public PhotoLoader(String apiUrl, SessionStore session) {
        this.apiUrl = apiUrl;
        this.session = session;
    }

    public static PhotoLoader of(View view) {
        return ((BuildMyCarApp) view.getContext().getApplicationContext()).photos();
    }

    /** Con photoId null deja la vista vacía, con su fondo. */
    public void show(ImageView view, @Nullable Long photoId, String size) {
        show(view, null, photoId, size);
    }

    /** Con buildId, la foto es de un build compartido, quizá de otro usuario. */
    public void show(ImageView view, @Nullable Long buildId, @Nullable Long photoId, String size) {
        if (photoId == null) {
            Glide.with(view).clear(view);
            return;
        }
        String parent = buildId == null ? "" : "builds/" + buildId + "/";
        Glide.with(view).load(url(parent + "photos/" + photoId + "/" + size)).into(view);
    }

    /** Imagen completa, para dibujar con ella. Espera a que llegue: no llamar desde el hilo de la pantalla. */
    public Bitmap download(Context context, long photoId) throws ExecutionException, InterruptedException {
        // Se copia porque Glide reutiliza las suyas en cuanto las da por libres.
        FutureTarget<Bitmap> target = Glide.with(context).asBitmap().load(url("photos/" + photoId + "/" + IMAGE))
                .disallowHardwareConfig()
                .submit();
        try {
            return target.get().copy(Bitmap.Config.ARGB_8888, false);
        } finally {
            Glide.with(context).clear(target);
        }
    }

    private GlideUrl url(String path) {
        return new GlideUrl(apiUrl + "api/" + path, new LazyHeaders.Builder()
                .addHeader("Authorization", "Bearer " + session.token())
                .build());
    }

    /** Al cerrar la sesión no deben quedar fotos del usuario en el dispositivo. */
    public void clear(Context context) {
        Glide glide = Glide.get(context);
        glide.clearMemory();
        new Thread(glide::clearDiskCache).start();
    }
}
