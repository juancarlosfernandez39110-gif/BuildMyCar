package com.buildmycar.api.ai;

import com.buildmycar.api.subscription.StoreResponse;
import com.buildmycar.api.subscription.SubscriptionResponse;

/**
 * Permite avisar de que la IA no se puede usar antes de que el usuario escriba nada.
 *
 * @param available si este servidor tiene la IA activada
 * @param subscription null si el usuario no está suscrito
 * @param store null si en este servidor no se puede comprar la suscripción
 */
public record AiStatusResponse(boolean available, boolean subscriptionRequired, SubscriptionResponse subscription,
		StoreResponse store) {
}
