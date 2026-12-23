package com.buildmycar.api.car;

import java.util.Locale;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Datos de un coche, tanto al crearlo como al editarlo. */
public record CarRequest(
		@NotBlank(message = "La marca es obligatoria")
		@Size(max = 50, message = "La marca no puede superar los 50 caracteres")
		String brand,

		@NotBlank(message = "El modelo es obligatorio")
		@Size(max = 100, message = "El modelo no puede superar los 100 caracteres")
		String model,

		@NotNull(message = "El año es obligatorio")
		@CarYear(message = "El año no es válido")
		Integer year,

		@NotBlank(message = "El motor es obligatorio")
		@Size(max = 100, message = "El motor no puede superar los 100 caracteres")
		String engine,

		@Size(max = 15, message = "La matrícula no puede superar los 15 caracteres")
		String licensePlate,

		@Size(max = 2000, message = "Las notas no pueden superar los 2000 caracteres")
		String notes) {

	public CarRequest {
		brand = clean(brand);
		model = clean(model);
		engine = clean(engine);
		licensePlate = clean(licensePlate);
		if (licensePlate != null) {
			licensePlate = licensePlate.toUpperCase(Locale.ROOT);
		}
		notes = clean(notes);
	}

	/** Quita los espacios de los extremos; un texto vacío equivale a no enviarlo. */
	private static String clean(String value) {
		return value == null || value.isBlank() ? null : value.strip();
	}
}
