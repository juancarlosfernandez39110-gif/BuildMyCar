package com.buildmycar.api.car;

import jakarta.validation.constraints.NotNull;

/** Aspecto del coche en 3D. Sin carrocería, se usa la habitual de su modelo. */
public record CarLookRequest(
		@NotNull(message = "El color es obligatorio")
		CarColor color,

		CarBody body) {
}
