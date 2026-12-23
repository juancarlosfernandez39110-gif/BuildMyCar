package com.buildmycar.api.subscription;

import java.util.Optional;

/** Tienda que cobra la suscripción. */
interface Store {

	boolean isAvailable();

	/** Vacío si la tienda no conoce la compra o no es de ningún plan. */
	Optional<StorePurchase> find(String purchaseToken);

	/** Confirma que se ha entregado lo comprado. Si no se hace en 3 días, Google devuelve el dinero. */
	void acknowledge(Plan plan, String purchaseToken);
}
