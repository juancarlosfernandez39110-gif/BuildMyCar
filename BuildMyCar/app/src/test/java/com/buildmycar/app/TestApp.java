package com.buildmycar.app;

import java.io.IOException;
import java.io.UncheckedIOException;

import mockwebserver3.MockWebServer;

/** La app conectada a un servidor simulado. */
public class TestApp extends BuildMyCarApp {

    public final MockWebServer server = new MockWebServer();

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
    public void onTerminate() {
        server.close();
        super.onTerminate();
    }
}
