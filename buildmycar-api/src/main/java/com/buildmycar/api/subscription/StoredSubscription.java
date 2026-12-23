package com.buildmycar.api.subscription;

import java.time.Duration;
import java.time.Instant;

/** Lo último que se sabe de la suscripción de un usuario. */
record StoredSubscription(String purchaseToken, Plan plan, Plan nextPlan, String orderId, Instant accessUntil,
		boolean renews, int requests, Instant checkedAt) {

	/** Tiempo máximo que tarda en notarse una devolución. */
	private static final Duration ACTIVE_CHECK = Duration.ofHours(1);
	private static final Duration ENDED_CHECK = Duration.ofMinutes(5);

	boolean isActive(Instant now) {
		return accessUntil != null && now.isBefore(accessUntil);
	}

	/** Las renovaciones, cancelaciones y devoluciones solo se conocen preguntando a la tienda. */
	boolean needsCheck(Instant now) {
		if (isActive(now)) {
			return checkedAt.plus(ACTIVE_CHECK).isBefore(now);
		}
		boolean justEnded = accessUntil != null && checkedAt.isBefore(accessUntil);
		return justEnded || checkedAt.plus(ENDED_CHECK).isBefore(now);
	}
}
