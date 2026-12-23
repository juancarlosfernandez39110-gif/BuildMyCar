package com.buildmycar.app;

import com.buildmycar.app.subscription.Shop;

import java.io.IOException;
import java.io.UncheckedIOException;

import mockwebserver3.MockWebServer;

/** La app conectada a un servidor simulado. */
public class TestApp extends BuildMyCarApp {

    public final MockWebServer server = new MockWebServer();
    final FakeShop shop = new FakeShop();

    @Override
    protected String apiUrl() {
        try {
            server.start();
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
        return server.url("/").toString();
    }

    @Override
    public Shop openShop(Shop.Listener listener) {
        shop.listener = listener;
        return shop;
    }

    @Override
    public void onTerminate() {
        server.close();
        super.onTerminate();
    }
}
