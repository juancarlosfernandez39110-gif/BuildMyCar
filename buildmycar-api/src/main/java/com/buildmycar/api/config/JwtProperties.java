package com.buildmycar.api.config;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.jwt")
public record JwtProperties(String secret, Duration expiration) {

	private static final int MIN_SECRET_BYTES = 32;

	public JwtProperties {
		if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
			throw new IllegalArgumentException(
					"Falta JWT_SECRET o tiene menos de 32 caracteres. Mira cómo generarlo en buildmycar-api/README.md");
		}
		if (expiration == null || !expiration.isPositive()) {
			throw new IllegalArgumentException("JWT_EXPIRATION debe ser mayor que cero (por ejemplo, 7d)");
		}
	}

	@Override
	public String toString() {
		return "JwtProperties[expiration=" + expiration + "]";
	}
}
