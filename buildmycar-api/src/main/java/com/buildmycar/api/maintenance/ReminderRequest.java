package com.buildmycar.api.maintenance;

import java.time.LocalDate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** Datos de un aviso, tanto al crearlo como al editarlo. */
@Named
@ValidSchedule
public record ReminderRequest(
		@NotNull(message = Limits.TYPE_REQUIRED)
		MaintenanceType type,

		@Size(max = Limits.NAME, message = Limits.NAME_MESSAGE)
		String name,

		LocalDate dueOn,

		@PositiveOrZero(message = "Los kilómetros no pueden ser negativos")
		@Max(value = Limits.KM, message = Limits.KM_MESSAGE)
		Integer dueKm,

		@Min(value = 1, message = "Debe ser al menos 1 mes")
		@Max(value = 120, message = "No puede superar los 120 meses")
		Integer everyMonths,

		@Min(value = 1, message = "Debe ser al menos 1 km")
		@Max(value = 500_000, message = "No puede superar los 500.000 km")
		Integer everyKm) implements Named.Item {

	public ReminderRequest {
		name = Limits.nameFor(type, name);
	}
}
