package com.buildmycar.app.network;

import androidx.annotation.Nullable;

/** Estado de una petición: en marcha, terminada con datos o fallida. */
public final class ApiResult<T> {

    private enum State { LOADING, SUCCESS, ERROR }

    private final State state;
    @Nullable
    private final T data;
    @Nullable
    private final ApiError error;

    private ApiResult(State state, @Nullable T data, @Nullable ApiError error) {
        this.state = state;
        this.data = data;
        this.error = error;
    }

    static <T> ApiResult<T> loading() {
        return new ApiResult<>(State.LOADING, null, null);
    }

    static <T> ApiResult<T> success(@Nullable T data) {
        return new ApiResult<>(State.SUCCESS, data, null);
    }

    static <T> ApiResult<T> error(ApiError error) {
        return new ApiResult<>(State.ERROR, null, error);
    }

    public boolean isLoading() {
        return state == State.LOADING;
    }

    public boolean isSuccess() {
        return state == State.SUCCESS;
    }

    /** Null si la respuesta no lleva contenido, como al borrar. */
    @Nullable
    public T data() {
        return data;
    }

    /** Null salvo que la petición haya fallado. */
    @Nullable
    public ApiError error() {
        return error;
    }
}
