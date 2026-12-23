package com.buildmycar.app;

import android.app.Activity;

import com.buildmycar.app.subscription.Shop;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Tienda simulada: nadie paga nada. */
public class FakeShop implements Shop {

    final List<Owned> owned = new ArrayList<>();
    Listener listener;
    String bought;
    String buyer;
    Change change;

    @Override
    public void load(List<String> productIds) {
        listener.onLoaded(Map.of("ai_basic", "4,99\u00a0€", "ai_premium", "9,99\u00a0€"), List.copyOf(owned));
    }

    @Override
    public void buy(Activity screen, String productId, String accountId, Change newChange) {
        bought = productId;
        buyer = accountId;
        change = newChange;
    }

    @Override
    public void close() {
    }
}
