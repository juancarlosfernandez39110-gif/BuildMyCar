package com.buildmycar.api.subscription;

public class StoreUnavailableException extends RuntimeException {

	StoreUnavailableException() {
		super("No se ha podido comprobar la suscripción con Google Play. Inténtalo de nuevo en unos minutos");
	}
}
