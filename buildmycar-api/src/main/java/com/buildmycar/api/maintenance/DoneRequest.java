package com.buildmycar.api.maintenance;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.buildmycar.api.photo.PhotoDate;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/** Lo que se indica al marcar un aviso como hecho. El tipo y el nombre son los del aviso. */
public record DoneRequest(
		@NotNull(message = "La fecha es obligatoria")
		@PhotoDate(message = "La fecha no puede ser futura ni anterior a 1886")
		LocalDate doneOn,

		@PositiveOrZero(message = "Los kilómetros no pueden ser negativos")
		@Max(value = Limits.KM, message = Limits.KM_MESSAGE)
		Integer km,

		@NotNull(message = "El coste es obligatorio (puede ser 0)")
		@PositiveOrZero(message = "El coste no puede ser negativo")
		@Digits(integer = 8, fraction = 2, message = "El coste admite hasta 8 cifras y 2 decimales")
		BigDecimal cost) {
}
