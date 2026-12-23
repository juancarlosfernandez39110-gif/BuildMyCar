package com.buildmycar.app.subscription;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;

import com.buildmycar.app.R;
import com.buildmycar.app.ai.AiStatus;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.ListActivity;
import com.buildmycar.app.ui.Row;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Planes de la IA: contratar, cambiar y ver lo que queda. Se cancela en Google Play. */
public class SubscriptionActivity extends ListActivity {

    private static final String MANAGE_URL = "https://play.google.com/store/account/subscriptions?package=";

    private SubscriptionViewModel model;

    @Override
    protected void createScreen() {
        model = ApiViewModel.of(this, SubscriptionViewModel.class);
        createList(R.string.manage_subscription);
        setTitle(getString(R.string.subscription));
        setAddButtonVisible(false);
        showState();

        observe(model.status, this::load, status -> {
            model.onStatus(status);
            showState();
        });
        observe(model.activation, model::retryActivation, subscription -> load());
        model.prices.observe(this, prices -> showState());
        model.message().observe(this, text -> {
            if (text != null) {
                model.messageShown();
                explain(text);
            }
        });
    }

    @Override
    protected void load() {
        model.load();
    }

    private void showState() {
        AiStatus status = model.current();
        if (status == null) {
            return;
        }
        Subscription subscription = status.subscription();
        setAddButtonVisible(subscription != null);
        setHeader(subscription != null ? describe(subscription) : getString(R.string.subscription_help));
        Map<String, String> prices = model.prices.getValue();
        if (!status.isAvailable() || status.store() == null) {
            showRows(List.of(), getString(R.string.subscription_unavailable), false);
        } else if (prices != null) {
            List<Row> rows = status.store().plans().stream()
                    .filter(offer -> prices.containsKey(offer.productId()))
                    .map(offer -> toRow(offer, prices.get(offer.productId()), subscription))
                    .collect(Collectors.toList());
            showRows(rows, getString(rows.isEmpty() ? R.string.subscription_unavailable
                    : R.string.subscription_terms), false);
        }
    }

    private String describe(Subscription subscription) {
        String text = getString(R.string.subscription_plan, getString(subscription.plan().label)) + "\n"
                + getString(R.string.requests_left, subscription.remaining(), subscription.monthlyLimit()) + "\n";
        if (!subscription.renews()) {
            return text + getString(R.string.subscription_ends, subscription.until());
        }
        return text + (subscription.nextPlan() == null
                ? getString(R.string.subscription_renews, subscription.until())
                : getString(R.string.subscription_changes, subscription.until(),
                        getString(subscription.nextPlan().label)));
    }

    private Row toRow(StoreInfo.Offer offer, String price, Subscription subscription) {
        boolean current = subscription != null && subscription.plan() == offer.plan();
        return new Row(offer.plan().ordinal(),
                getString(R.string.plan_title, getString(offer.plan().label), price),
                getString(R.string.plan_requests, offer.monthlyLimit()),
                current ? getString(R.string.plan_current) : null);
    }

    @Override
    protected void openItem(long id) {
        AiStatus status = model.current();
        Plan plan = Plan.values()[(int) id];
        Subscription subscription = status.subscription();
        if (subscription != null && (subscription.plan() == plan || subscription.nextPlan() == plan)) {
            return;
        }
        Integer problem = model.whyNot();
        if (problem != null) {
            explain(problem);
            return;
        }
        StoreInfo.Offer offer = status.store().plans().stream().filter(item -> item.plan() == plan)
                .findFirst().orElseThrow();
        if (subscription == null) {
            model.buy(this, offer);
            return;
        }
        String name = getString(plan.label);
        String price = model.prices.getValue().get(offer.productId());
        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.change_plan_title, name))
                .setMessage(plan.compareTo(subscription.plan()) > 0
                        ? getString(R.string.upgrade_message, price, offer.monthlyLimit())
                        : getString(R.string.downgrade_message, subscription.until(), price))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.change_plan, (dialog, which) -> model.buy(this, offer))
                .show();
    }

    @Override
    protected void addItem() {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(MANAGE_URL + getPackageName())));
        } catch (ActivityNotFoundException ex) {
            explain(R.string.link_not_opened);
        }
    }

    private void explain(int text) {
        new MaterialAlertDialogBuilder(this).setMessage(text).setPositiveButton(R.string.close, null).show();
    }
}
