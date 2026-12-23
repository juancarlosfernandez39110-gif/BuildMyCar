package com.buildmycar.app.subscription;

import android.app.Activity;
import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.buildmycar.app.BuildMyCarApp;
import com.buildmycar.app.R;
import com.buildmycar.app.ai.AiStatus;
import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.ui.ApiViewModel;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class SubscriptionViewModel extends ApiViewModel implements Shop.Listener {

    final ApiRequest<AiStatus> status = new ApiRequest<>();
    final ApiRequest<Subscription> activation = new ApiRequest<>();
    /** Null hasta que la tienda responde. */
    final MutableLiveData<Map<String, String>> prices = new MutableLiveData<>();
    private final MutableLiveData<Integer> message = new MutableLiveData<>();
    private final Shop shop;
    private final Set<String> sent = new HashSet<>();
    private List<Shop.Owned> owned = List.of();
    @Nullable
    private AiStatus current;
    private String pendingToken;

    public SubscriptionViewModel(@NonNull Application application) {
        super(application);
        shop = ((BuildMyCarApp) application).openShop(this);
    }

    void load() {
        if (!status.isRunning()) {
            status.run(api.aiStatus());
        }
    }

    void onStatus(AiStatus loaded) {
        current = loaded;
        if (loaded.isAvailable() && loaded.store() != null) {
            shop.load(loaded.store().plans().stream().map(StoreInfo.Offer::productId).collect(Collectors.toList()));
        }
    }

    @Nullable
    AiStatus current() {
        return current;
    }

    LiveData<Integer> message() {
        return message;
    }

    void messageShown() {
        message.setValue(null);
    }

    @Override
    public void onLoaded(Map<String, String> newPrices, List<Shop.Owned> newOwned) {
        owned = newOwned;
        prices.setValue(newPrices);
        Shop.Owned mine = mine();
        // Una compra pagada que no llegó al servidor, por ejemplo por falta de conexión.
        if (mine != null && (!mine.acknowledged() || current.subscription() == null) && sent.add(mine.token())) {
            activate(mine.token());
        }
    }

    @Override
    public void onBought(Shop.Owned purchase) {
        sent.add(purchase.token());
        activate(purchase.token());
    }

    @Override
    public void onMessage(int text) {
        message.setValue(text);
    }

    private void activate(String token) {
        pendingToken = token;
        retryActivation();
    }

    void retryActivation() {
        activation.run(api.activateSubscription(new PurchaseToSend(pendingToken)));
    }

    /** Compra de esta cuenta de BuildMyCar en este móvil; null si no hay. */
    @Nullable
    private Shop.Owned mine() {
        return owned.stream()
                .filter(purchase -> purchase.accountId() == null
                        || purchase.accountId().equals(current.store().accountId()))
                .findFirst().orElse(null);
    }

    /** Null si se puede comprar o cambiar de plan; si no, el motivo. */
    @Nullable
    Integer whyNot() {
        if (current.subscription() == null) {
            if (owned.isEmpty()) {
                return null;
            }
            return mine() == null ? R.string.purchase_of_other_account : R.string.purchase_unconfirmed;
        }
        return mine() == null ? R.string.purchase_on_other_phone : null;
    }

    void buy(Activity screen, StoreInfo.Offer offer) {
        Subscription subscription = current.subscription();
        Shop.Change change = subscription == null ? null
                : new Shop.Change(mine(), offer.plan().compareTo(subscription.plan()) > 0);
        shop.buy(screen, offer.productId(), current.store().accountId(), change);
    }

    @Override
    protected void onCleared() {
        shop.close();
    }
}
