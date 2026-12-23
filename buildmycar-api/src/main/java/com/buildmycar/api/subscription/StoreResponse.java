package com.buildmycar.api.subscription;

import java.util.List;

/** Lo que la app necesita para comprar. La cuenta es un resumen ilegible: Google no admite datos personales. */
public record StoreResponse(String accountId, List<PlanOffer> plans) {
}
