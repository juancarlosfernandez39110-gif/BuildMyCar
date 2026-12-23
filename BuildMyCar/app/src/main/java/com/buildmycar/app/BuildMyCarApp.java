package com.buildmycar.app;

import android.app.Application;

import com.buildmycar.app.network.ApiFactory;
import com.buildmycar.app.network.BuildMyCarApi;
import com.buildmycar.app.session.SessionStore;

public class BuildMyCarApp extends Application {

    private SessionStore session;
    private BuildMyCarApi api;

    @Override
    public void onCreate() {
        super.onCreate();
        session = new SessionStore(this);
        api = ApiFactory.create(apiUrl(), session);
    }

    /** Las pruebas la cambian por un servidor simulado. */
    protected String apiUrl() {
        return BuildConfig.API_URL;
    }

    public SessionStore session() {
        return session;
    }

    public BuildMyCarApi api() {
        return api;
    }
}
