package com.buildmycar.api.photo;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

import org.springframework.format.annotation.DateTimeFormat;

import com.buildmycar.api.date.PastDay;

/** Datos de una foto, tanto al subirla (como formulario, junto al archivo) como al editarla (como JSON). */
public record PhotoRequest(
		@NotNull(message = "El momento es obligatorio")
		PhotoStage stage,

		@NotNull(message = "La fecha es obligatoria")
		@PastDay(message = "La fecha no puede ser futura ni anterior a 1886")
		@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
		LocalDate takenOn) {
}
