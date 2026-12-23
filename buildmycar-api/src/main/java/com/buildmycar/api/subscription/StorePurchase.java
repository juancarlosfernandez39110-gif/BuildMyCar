package com.buildmycar.api.subscription;

import java.time.Instant;

/**
 * @param accountId cuenta de BuildMyCar que compró, tal como la envió la app; null si no consta
 * @param nextPlan plan al que cambia al renovarse; null si sigue en el mismo
 * @param orderId último pago realizado
 * @param accessUntil null si no da acceso: caducada, devuelta, en pausa o sin pagar
 */
record StorePurchase(String accountId, Plan plan, Plan nextPlan, String orderId, Instant accessUntil,
		boolean renews, boolean acknowledged) {
}
