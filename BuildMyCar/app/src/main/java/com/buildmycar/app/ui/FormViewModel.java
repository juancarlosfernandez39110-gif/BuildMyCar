package com.buildmycar.app.ui;

import android.app.Application;

import androidx.annotation.NonNull;

import com.buildmycar.app.network.ApiRequest;

import retrofit2.Call;

/** Formulario para crear un dato o, si recibe un id, editarlo. */
public abstract class FormViewModel<T> extends ApiViewModel {

    public final ApiRequest<T> loading = new ApiRequest<>();
    public final ApiRequest<T> saving = new ApiRequest<>();
    public final ApiRequest<Void> deleting = new ApiRequest<>();

    /** Evita que al girar la pantalla lo escrito se sustituya por lo guardado. */
    boolean filled;

    protected FormViewModel(@NonNull Application application) {
        super(application);
    }

    protected abstract Call<T> loadCall(long id);

    protected abstract Call<T> createCall(long parentId, T item);

    protected abstract Call<T> updateCall(long id, T item);
}
