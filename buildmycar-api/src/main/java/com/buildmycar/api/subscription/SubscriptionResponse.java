package com.buildmycar.api.subscription;

import java.time.Instant;

/**
 * @param until cuándo se renueva o, si no se renueva, cuándo termina
 * @param nextPlan plan al que cambia al renovarse; null si sigue en el mismo
 */
public record SubscriptionResponse(Plan plan, int monthlyLimit, int remaining, Instant until, boolean renews,
		Plan nextPlan) {
}
