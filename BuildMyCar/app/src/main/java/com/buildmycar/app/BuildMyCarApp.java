package com.buildmycar.app;

import android.app.Application;

import com.buildmycar.app.network.ApiFactory;
import com.buildmycar.app.network.BuildMyCarApi;
import com.buildmycar.app.photo.PhotoLoader;
import com.buildmycar.app.session.SessionStore;
import com.buildmycar.app.subscription.GooglePlayShop;
import com.buildmycar.app.subscription.Shop;

public class BuildMyCarApp extends Application {

    private SessionStore session;
    private BuildMyCarApi api;
    private PhotoLoader photos;

    @Override
    public void onCreate() {
        super.onCreate();
        session = new SessionStore(this);
        String url = apiUrl();
        api = ApiFactory.create(url, session);
        photos = new PhotoLoader(url, session);
    }

    /** Las pruebas la cambian por un servidor simulado. */
    protected String apiUrl() {
        return BuildConfig.API_URL;
    }

    /** Las pruebas la cambian por una tienda simulada. */
    public Shop openShop(Shop.Listener listener) {
        return new GooglePlayShop(this, listener);
    }

    public SessionStore session() {
        return session;
    }

    public BuildMyCarApi api() {
        return api;
    }

    public PhotoLoader photos() {
        return photos;
    }
}
