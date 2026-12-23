package com.buildmycar.api.subscription;

public class SubscriptionRequiredException extends RuntimeException {

	SubscriptionRequiredException() {
		super("Las ayudas de IA son para suscriptores. Puedes suscribirte desde la app de Android");
	}
}
