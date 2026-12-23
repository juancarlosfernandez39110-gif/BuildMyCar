package com.buildmycar.api.social;

import jakarta.validation.constraints.Size;

/** Cómo se comparte un proyecto. Si no se indica, los costes quedan ocultos. */
public record SharingRequest(
		@Size(max = 1000, message = "La descripción no puede superar los 1000 caracteres")
		String description,

		Boolean showCosts) {

	public SharingRequest {
		description = Texts.stripToNull(description);
		showCosts = showCosts != null && showCosts;
	}
}
