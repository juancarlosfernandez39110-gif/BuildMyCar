package com.buildmycar.app.subscription;

/** Compra que el servidor comprueba con Google Play. */
public final class PurchaseToSend {

    private final String purchaseToken;

    public PurchaseToSend(String purchaseToken) {
        this.purchaseToken = purchaseToken;
    }
}
