package com.buildmycar.api.subscription;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Los precios no están aquí: se ponen en Google Play Console.
 *
 * @param required si la IA es solo para suscriptores
 * @param credentials archivo con la clave de la cuenta de servicio de Google; sin él no se puede suscribir nadie
 */
@ConfigurationProperties("app.subscription")
public record SubscriptionProperties(boolean required, Map<Plan, PlanProperties> plans, String credentials,
		String packageName, Duration timeout, String baseUrl) {

	public SubscriptionProperties {
		for (Plan plan : Plan.values()) {
			if (plans == null || !plans.containsKey(plan)) {
				throw new IllegalArgumentException("Falta configurar el plan " + plan);
			}
		}
	}

	boolean hasStore() {
		return credentials != null && !credentials.isBlank();
	}

	int monthlyLimit(Plan plan) {
		return plans.get(plan).monthlyLimit();
	}

	Optional<Plan> planOf(String productId) {
		return plans.entrySet().stream()
				.filter(plan -> plan.getValue().productId().equals(productId))
				.map(Map.Entry::getKey)
				.findFirst();
	}
}
