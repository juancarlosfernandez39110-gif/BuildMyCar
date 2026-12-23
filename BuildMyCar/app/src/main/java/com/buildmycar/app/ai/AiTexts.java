package com.buildmycar.app.ai;

import android.content.Context;

import androidx.annotation.Nullable;

import com.buildmycar.app.R;
import com.buildmycar.app.subscription.Subscription;

final class AiTexts {

    private AiTexts() {
    }

    /** Por qué no se puede pedir nada a la IA. */
    static String whyNot(Context context, AiStatus status) {
        if (!status.isAvailable()) {
            return context.getString(R.string.ai_unavailable);
        }
        Subscription subscription = status.subscription();
        if (subscription == null) {
            return context.getString(R.string.ai_needs_subscription);
        }
        return context.getString(R.string.requests_spent, subscription.monthlyLimit()) + "\n"
                + context.getString(subscription.renews() ? R.string.subscription_renews
                        : R.string.subscription_ends, subscription.until());
    }

    /** Null si no hay límite mensual. */
    @Nullable
    static String requestsLeft(Context context, AiStatus status) {
        Subscription subscription = status.subscription();
        return subscription == null ? null
                : context.getString(R.string.requests_left, subscription.remaining(), subscription.monthlyLimit());
    }
}
