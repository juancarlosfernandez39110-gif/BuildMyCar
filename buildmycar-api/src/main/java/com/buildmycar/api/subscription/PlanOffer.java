package com.buildmycar.api.subscription;

public record PlanOffer(Plan plan, String productId, int monthlyLimit) {
}
