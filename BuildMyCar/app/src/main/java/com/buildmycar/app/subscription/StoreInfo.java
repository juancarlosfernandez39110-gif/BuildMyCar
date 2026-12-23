package com.buildmycar.app.subscription;

import java.util.List;

/** Lo que hace falta para comprar en Google Play. */
public final class StoreInfo {

    private String accountId;
    private List<Offer> plans;

    /** Cuenta de BuildMyCar que compra, sin datos personales. */
    public String accountId() {
        return accountId;
    }

    public List<Offer> plans() {
        return plans;
    }

    public static final class Offer {

        private Plan plan;
        private String productId;
        private int monthlyLimit;

        public Plan plan() {
            return plan;
        }

        public String productId() {
            return productId;
        }

        public int monthlyLimit() {
            return monthlyLimit;
        }
    }
}
