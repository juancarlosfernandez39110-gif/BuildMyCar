package com.buildmycar.app.subscription;

import android.app.Activity;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import java.util.List;
import java.util.Map;

/** Tienda del móvil. Avisa siempre en el hilo de la pantalla. */
public interface Shop {

    /** @param accountId cuenta de BuildMyCar que la hizo; null si no consta */
    record Owned(String productId, String token, @Nullable String accountId, boolean acknowledged) {
    }

    /** Suscripción que se sustituye, para no pagar las dos. */
    record Change(Owned from, boolean now) {
    }

    interface Listener {

        /** @param prices precio de cada producto, tal como lo escribe la tienda */
        void onLoaded(Map<String, String> prices, List<Owned> owned);

        void onBought(Owned purchase);

        /** Compra que no se ha hecho o que todavía no está pagada, con el motivo. */
        void onMessage(@StringRes int message);
    }

    void load(List<String> productIds);

    void buy(Activity screen, String productId, String accountId, @Nullable Change change);

    void close();
}
