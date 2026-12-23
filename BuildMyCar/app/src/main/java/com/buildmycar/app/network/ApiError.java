package com.buildmycar.app.network;

import android.content.Context;

import androidx.annotation.Nullable;

import com.buildmycar.app.R;
import com.buildmycar.app.photo.UnreadablePhotoException;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.util.Collections;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Response;

/** Fallo de una petición: sin conexión, o la respuesta "problem+json" de la API. */
public final class ApiError {

    private static final int NO_RESPONSE = 0;
    private static final int UNREADABLE = -1;
    private static final int UNREADABLE_PHOTO = -2;
    private static final int UNAUTHORIZED = 401;

    private final int status;
    @Nullable
    private final String detail;
    private final Map<String, String> fieldErrors;

    private ApiError(int status, @Nullable String detail, @Nullable Map<String, String> fieldErrors) {
        this.status = status;
        this.detail = detail;
        this.fieldErrors = fieldErrors == null ? Collections.emptyMap() : fieldErrors;
    }

    /** La petición no ha terminado. */
    static ApiError from(Throwable failure) {
        if (failure instanceof UnreadablePhotoException) {
            return new ApiError(UNREADABLE_PHOTO, null, null);
        }
        // Si no es un fallo de conexión, la respuesta ha llegado, pero no se entiende.
        return new ApiError(failure instanceof IOException ? NO_RESPONSE : UNREADABLE, null, null);
    }

    static ApiError from(Response<?> response) {
        Problem problem = null;
        try (ResponseBody body = response.errorBody()) {
            problem = body == null ? null : new Gson().fromJson(body.string(), Problem.class);
        } catch (IOException | JsonParseException ex) {
            // La respuesta no viene de la API (por ejemplo, de un proxy): se muestra el mensaje genérico.
        }
        return problem == null
                ? new ApiError(response.code(), null, null)
                : new ApiError(response.code(), problem.detail, problem.errors);
    }

    public boolean isUnauthorized() {
        return status == UNAUTHORIZED;
    }

    /** Mensaje de cada campo con datos incorrectos; vacío si el fallo es otro. */
    public Map<String, String> fieldErrors() {
        return fieldErrors;
    }

    public String message(Context context) {
        if (status == NO_RESPONSE) {
            return context.getString(R.string.error_connection);
        }
        if (status == UNREADABLE_PHOTO) {
            return context.getString(R.string.photo_unreadable);
        }
        return detail == null ? context.getString(R.string.error_unexpected) : detail;
    }

    private static final class Problem {
        String detail;
        Map<String, String> errors;
    }
}
