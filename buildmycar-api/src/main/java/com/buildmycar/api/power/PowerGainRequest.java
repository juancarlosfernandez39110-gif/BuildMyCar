package com.buildmycar.api.power;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import com.buildmycar.api.photo.PhotoDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Datos de una mejora de potencia, tanto al crearla como al editarla. La potencia va en CV. */
public record PowerGainRequest(
		@NotNull(message = "La potencia de antes es obligatoria")
		@DecimalMin(value = "1", message = "La potencia debe ser al menos 1 CV")
		@Digits(integer = 4, fraction = 1, message = "La potencia admite hasta 4 cifras y 1 decimal")
		BigDecimal powerBefore,

		@DecimalMin(value = "1", message = "La potencia debe ser al menos 1 CV")
		@Digits(integer = 4, fraction = 1, message = "La potencia admite hasta 4 cifras y 1 decimal")
		BigDecimal powerAfter,

		@NotNull(message = "El origen de los datos es obligatorio")
		PowerSource source,

		@NotNull(message = "La fecha es obligatoria")
		@PhotoDate(message = "La fecha no puede ser futura ni anterior a 1886")
		LocalDate measuredOn,

		@Size(max = 100, message = "No puedes elegir más de 100 piezas")
		Set<@NotNull(message = "La pieza no es válida") Long> modificationIds) {

	public PowerGainRequest {
		modificationIds = modificationIds == null ? Set.of() : modificationIds;
	}
}
