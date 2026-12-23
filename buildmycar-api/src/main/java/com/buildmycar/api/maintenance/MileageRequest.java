package com.buildmycar.api.maintenance;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record MileageRequest(
		@NotNull(message = "Los kilómetros son obligatorios")
		@PositiveOrZero(message = "Los kilómetros no pueden ser negativos")
		@Max(value = Limits.KM, message = Limits.KM_MESSAGE)
		Integer km) {
}
