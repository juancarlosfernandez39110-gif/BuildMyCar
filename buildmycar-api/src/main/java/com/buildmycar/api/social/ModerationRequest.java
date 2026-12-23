package com.buildmycar.api.social;

import jakarta.validation.constraints.NotNull;

/** Retirar lo denunciado, o dejarlo visible (también si ya se había retirado) y descartar sus denuncias. */
public record ModerationRequest(
		@NotNull(message = "La decisión es obligatoria")
		Decision decision) {

	public enum Decision {
		REMOVE, KEEP
	}
}
