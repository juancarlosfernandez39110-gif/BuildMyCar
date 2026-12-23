package com.buildmycar.api.ai;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Qué quiere conseguir el usuario y, si quiere, cuánto puede gastar en las piezas nuevas. */
public record SuggestionsRequest(
		@NotBlank(message = "Cuenta qué quieres conseguir")
		@Size(max = 500, message = "El objetivo no puede superar los 500 caracteres")
		String goal,

		@Positive(message = "El presupuesto debe ser mayor que cero")
		@Digits(integer = 8, fraction = 2, message = "El presupuesto admite hasta 8 cifras y 2 decimales")
		BigDecimal budget) {

	public SuggestionsRequest {
		goal = goal == null ? null : goal.strip();
	}
}
