package com.buildmycar.api.subscription;

public class SubscriptionRequiredException extends RuntimeException {

	SubscriptionRequiredException() {
		super("El preparador virtual es para suscriptores. Puedes suscribirte desde la app de Android");
	}
}
