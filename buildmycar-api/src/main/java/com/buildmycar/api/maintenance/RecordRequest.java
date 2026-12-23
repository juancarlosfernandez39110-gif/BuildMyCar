package com.buildmycar.api.maintenance;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.buildmycar.api.photo.PhotoDate;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** Datos de un mantenimiento hecho, tanto al apuntarlo como al editarlo. */
@Named
public record RecordRequest(
		@NotNull(message = Limits.TYPE_REQUIRED)
		MaintenanceType type,

		@Size(max = Limits.NAME, message = Limits.NAME_MESSAGE)
		String name,

		@NotNull(message = "La fecha es obligatoria")
		@PhotoDate(message = "La fecha no puede ser futura ni anterior a 1886")
		LocalDate doneOn,

		@PositiveOrZero(message = "Los kilómetros no pueden ser negativos")
		@Max(value = Limits.KM, message = Limits.KM_MESSAGE)
		Integer km,

		@NotNull(message = "El coste es obligatorio (puede ser 0)")
		@PositiveOrZero(message = "El coste no puede ser negativo")
		@Digits(integer = 8, fraction = 2, message = "El coste admite hasta 8 cifras y 2 decimales")
		BigDecimal cost) implements Named.Item {

	public RecordRequest {
		name = Limits.nameFor(type, name);
	}
}
