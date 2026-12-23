package com.buildmycar.api.part;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Pieza que se añade a un proyecto. */
public record AddPartRequest(
		@NotNull(message = "Indica la pieza")
		Long partId,

		@Min(value = 1, message = "La cantidad debe ser al menos 1")
		@Max(value = 9999, message = "La cantidad no puede superar 9999")
		Integer quantity) {
}
