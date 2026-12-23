package com.buildmycar.app.ai;

import androidx.annotation.Nullable;

import com.buildmycar.app.subscription.StoreInfo;
import com.buildmycar.app.subscription.Subscription;

/** Si el servidor tiene activadas las ayudas de IA y si el usuario puede usarlas. */
public final class AiStatus {

    private boolean available;
    private boolean subscriptionRequired;
    @Nullable
    private Subscription subscription;
    @Nullable
    private StoreInfo store;

    public boolean isAvailable() {
        return available;
    }

    /** Null si no está suscrito. */
    @Nullable
    public Subscription subscription() {
        return subscription;
    }

    /** Null si en este servidor no se puede comprar la suscripción. */
    @Nullable
    public StoreInfo store() {
        return store;
    }

    public boolean canAsk() {
        return available && (!subscriptionRequired || (subscription != null && subscription.remaining() > 0));
    }
}
