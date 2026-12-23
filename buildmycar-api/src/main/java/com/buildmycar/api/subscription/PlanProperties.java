package com.buildmycar.api.subscription;

/** @param productId identificador de la suscripción en Google Play Console */
public record PlanProperties(String productId, int monthlyLimit) {

	public PlanProperties {
		if (monthlyLimit < 1) {
			throw new IllegalArgumentException("Las peticiones de un plan deben ser más de cero");
		}
	}
}
