package com.buildmycar.app.subscription;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.android.billingclient.api.AccountIdentifiers;
import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClient.BillingResponseCode;
import com.android.billingclient.api.BillingClient.ProductType;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingFlowParams.ProductDetailsParams;
import com.android.billingclient.api.BillingFlowParams.ProductDetailsParams.SubscriptionProductReplacementParams;
import com.android.billingclient.api.BillingFlowParams.ProductDetailsParams.SubscriptionProductReplacementParams.ReplacementMode;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.PendingPurchasesParams;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.android.billingclient.api.QueryPurchasesParams;
import com.buildmycar.app.R;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Google Play. No da acceso a nada: eso lo decide el servidor, que comprueba cada compra. */
public final class GooglePlayShop implements Shop {

    private final Handler screenThread = new Handler(Looper.getMainLooper());
    private final BillingClient client;
    private final Listener listener;
    private final Map<String, ProductDetails> products = new HashMap<>();

    public GooglePlayShop(Context context, Listener listener) {
        this.listener = listener;
        client = BillingClient.newBuilder(context)
                .setListener((result, purchases) -> screenThread.post(() -> onPurchases(result, purchases)))
                .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
                .enableAutoServiceReconnection()
                .build();
    }

    @Override
    public void load(List<String> productIds) {
        if (client.isReady()) {
            loadProducts(productIds);
            return;
        }
        client.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(@NonNull BillingResult result) {
                if (isOk(result)) {
                    loadProducts(productIds);
                } else {
                    fail(R.string.store_unavailable);
                }
            }

            @Override
            public void onBillingServiceDisconnected() {
                // Se vuelve a conectar sola en la siguiente petición.
            }
        });
    }

    private void loadProducts(List<String> productIds) {
        QueryProductDetailsParams query = QueryProductDetailsParams.newBuilder()
                .setProductList(productIds.stream()
                        .map(id -> QueryProductDetailsParams.Product.newBuilder()
                                .setProductId(id).setProductType(ProductType.SUBS).build())
                        .collect(Collectors.toList()))
                .build();
        client.queryProductDetailsAsync(query, (result, found) -> {
            if (isOk(result)) {
                loadPurchases(found.getProductDetailsList());
            } else {
                fail(R.string.store_unavailable);
            }
        });
    }

    private void loadPurchases(List<ProductDetails> found) {
        client.queryPurchasesAsync(QueryPurchasesParams.newBuilder().setProductType(ProductType.SUBS).build(),
                (result, purchases) -> screenThread.post(() -> {
                    if (!isOk(result)) {
                        listener.onMessage(R.string.store_unavailable);
                        return;
                    }
                    Map<String, String> prices = new HashMap<>();
                    for (ProductDetails product : found) {
                        ProductDetails.SubscriptionOfferDetails plan = basePlan(product);
                        if (plan != null) {
                            products.put(product.getProductId(), product);
                            prices.put(product.getProductId(), priceOf(plan));
                        }
                    }
                    listener.onLoaded(prices, purchases.stream().filter(GooglePlayShop::isPaid)
                            .map(GooglePlayShop::toOwned).collect(Collectors.toList()));
                }));
    }

    @Override
    public void buy(Activity screen, String productId, String accountId, @Nullable Change change) {
        ProductDetails product = products.get(productId);
        ProductDetails.SubscriptionOfferDetails plan = product == null ? null : basePlan(product);
        if (plan == null) {
            listener.onMessage(R.string.store_unavailable);
            return;
        }
        ProductDetailsParams.Builder item = ProductDetailsParams.newBuilder()
                .setProductDetails(product).setOfferToken(plan.getOfferToken());
        BillingFlowParams.Builder flow = BillingFlowParams.newBuilder().setObfuscatedAccountId(accountId);
        if (change != null) {
            // Al subir de plan se paga entero y empieza otro mes; lo no gastado del anterior alarga la fecha.
            item.setSubscriptionProductReplacementParams(SubscriptionProductReplacementParams.newBuilder()
                    .setOldProductId(change.from().productId())
                    .setReplacementMode(change.now() ? ReplacementMode.CHARGE_FULL_PRICE : ReplacementMode.DEFERRED)
                    .build());
            flow.setSubscriptionUpdateParams(BillingFlowParams.SubscriptionUpdateParams.newBuilder()
                    .setOldPurchaseToken(change.from().token()).build());
        }
        BillingResult result = client.launchBillingFlow(screen,
                flow.setProductDetailsParamsList(List.of(item.build())).build());
        if (!isOk(result)) {
            onPurchases(result, null);
        }
    }

    private void onPurchases(BillingResult result, @Nullable List<Purchase> purchases) {
        switch (result.getResponseCode()) {
            case BillingResponseCode.OK -> {
                for (Purchase purchase : purchases == null ? List.<Purchase>of() : purchases) {
                    if (isPaid(purchase)) {
                        listener.onBought(toOwned(purchase));
                    } else {
                        listener.onMessage(R.string.purchase_pending);
                    }
                }
            }
            case BillingResponseCode.USER_CANCELED -> {
                // Lo ha cerrado el usuario: no hay nada que explicar.
            }
            case BillingResponseCode.ITEM_ALREADY_OWNED -> listener.onMessage(R.string.purchase_already_owned);
            default -> listener.onMessage(R.string.purchase_failed);
        }
    }

    private void fail(int message) {
        screenThread.post(() -> listener.onMessage(message));
    }

    @Override
    public void close() {
        client.endConnection();
    }

    private static boolean isOk(BillingResult result) {
        return result.getResponseCode() == BillingResponseCode.OK;
    }

    private static boolean isPaid(Purchase purchase) {
        return purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED;
    }

    private static Owned toOwned(Purchase purchase) {
        AccountIdentifiers account = purchase.getAccountIdentifiers();
        String accountId = account == null ? null : account.getObfuscatedAccountId();
        return new Owned(purchase.getProductsList().get(0).getProductId(), purchase.getPurchaseToken(),
                accountId == null || accountId.isEmpty() ? null : accountId, purchase.isAcknowledged());
    }

    /** La suscripción normal, sin ofertas. */
    @Nullable
    private static ProductDetails.SubscriptionOfferDetails basePlan(ProductDetails product) {
        List<ProductDetails.SubscriptionOfferDetails> plans = product.getSubscriptionOfferDetails();
        return plans == null ? null
                : plans.stream().filter(plan -> plan.getOfferId() == null).findFirst().orElse(null);
    }

    private static String priceOf(ProductDetails.SubscriptionOfferDetails plan) {
        List<ProductDetails.PricingPhase> phases = plan.getPricingPhases().getPricingPhaseList();
        return phases.get(phases.size() - 1).getFormattedPrice();
    }
}
