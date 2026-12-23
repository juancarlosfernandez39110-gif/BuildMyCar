package com.buildmycar.app.network;

import android.os.Handler;
import android.os.Looper;

import com.buildmycar.app.session.SessionStore;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class ApiFactory {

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
                    return chain.proceed(request.build());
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
