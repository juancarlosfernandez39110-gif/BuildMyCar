package com.buildmycar.app.network;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Petición observable. Vive en el ViewModel, así que sobrevive a los giros de pantalla. */
public class ApiRequest<T> extends LiveData<ApiResult<T>> {

    private Call<T> current;

    /** Lanza la petición. Si había otra en marcha, su respuesta ya no cuenta. */
    public void run(Call<T> call) {
        if (current != null) {
            current.cancel();
        }
        current = call;
        setValue(ApiResult.loading());
        call.enqueue(new Callback<T>() {
            @Override
            public void onResponse(@NonNull Call<T> call, @NonNull Response<T> response) {
                finish(call, response.isSuccessful()
                        ? ApiResult.success(response.body())
                        : ApiResult.error(ApiError.from(response)));
            }

            @Override
            public void onFailure(@NonNull Call<T> call, @NonNull Throwable failure) {
                finish(call, ApiResult.error(
                        failure instanceof IOException ? ApiError.noConnection() : ApiError.unexpected()));
            }
        });
    }

    public boolean isRunning() {
        return current != null;
    }

    private void finish(Call<T> call, ApiResult<T> result) {
        if (call == current) {
            current = null;
            setValue(result);
        }
    }
}
