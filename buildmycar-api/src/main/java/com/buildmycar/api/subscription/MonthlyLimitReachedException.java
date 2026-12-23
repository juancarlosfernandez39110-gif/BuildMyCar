package com.buildmycar.api.subscription;

public class MonthlyLimitReachedException extends RuntimeException {

	MonthlyLimitReachedException(int monthlyLimit, boolean renews) {
		super("Has gastado las " + monthlyLimit + " peticiones a la IA de este mes. "
				+ (renews ? "Tendrás más cuando se renueve tu suscripción" : "Tu suscripción no se va a renovar"));
	}
}
