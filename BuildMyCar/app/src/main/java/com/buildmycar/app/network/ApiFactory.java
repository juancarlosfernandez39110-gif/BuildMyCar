package com.buildmycar.app.network;

import android.os.Handler;
import android.os.Looper;

import com.buildmycar.app.session.SessionStore;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class ApiFactory {

    private static final int AI_TIMEOUT_SECONDS = 250;

    private ApiFactory() {
    }

    public static BuildMyCarApi create(String url, SessionStore session) {
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(chain -> {
                    Request.Builder request = chain.request().newBuilder();
                    String token = session.token();
                    if (token != null) {
                        request.header("Authorization", "Bearer " + token);
                    }
                    // La IA tarda mucho más que el resto: el servidor puede esperarla 2 minutos y reintentar una vez.
                    boolean waitsForAi = chain.request().url().pathSegments().contains("ai");
                    return (waitsForAi ? chain.withReadTimeout(AI_TIMEOUT_SECONDS, TimeUnit.SECONDS) : chain)
                            .proceed(request.build());
                })
                .build();
        return new Retrofit.Builder()
                .baseUrl(url)
                .client(client)
                .callbackExecutor(new Handler(Looper.getMainLooper())::post)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(BuildMyCarApi.class);
    }
}
