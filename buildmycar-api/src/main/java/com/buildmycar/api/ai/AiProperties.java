package com.buildmycar.api.ai;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Sin clave, la API funciona igual, pero las ayudas de IA responden que no están disponibles. */
@ConfigurationProperties("app.ai")
public record AiProperties(String apiKey, String model, int dailyLimit, Duration timeout, String baseUrl) {

	public AiProperties {
		if (dailyLimit < 0) {
			throw new IllegalArgumentException("AI_DAILY_LIMIT no puede ser negativo");
		}
	}

	boolean isConfigured() {
		return apiKey != null && !apiKey.isBlank();
	}

	/** Sin la clave, para que no acabe en los registros. */
	@Override
	public String toString() {
		return "AiProperties[model=" + model + ", dailyLimit=" + dailyLimit + "]";
	}
}
