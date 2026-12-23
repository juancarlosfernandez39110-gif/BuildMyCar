package com.buildmycar.api.part;

import java.math.BigDecimal;

import com.buildmycar.api.modification.ModificationCategory;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** Datos de una pieza personal, tanto al crearla como al editarla. */
public record PartRequest(
		@Size(max = 30, message = "La marca no puede superar los 30 caracteres")
		String brand,

		@NotBlank(message = "El nombre es obligatorio")
		@Size(max = 60, message = "El nombre no puede superar los 60 caracteres")
		String name,

		@NotNull(message = "La categoría es obligatoria")
		ModificationCategory category,

		@NotNull(message = "El precio es obligatorio")
		@PositiveOrZero(message = "El precio no puede ser negativo")
		@Digits(integer = 8, fraction = 2, message = "El precio admite hasta 8 cifras y 2 decimales")
		BigDecimal price,

		@Size(max = 500, message = "El enlace no puede superar los 500 caracteres")
		@Pattern(regexp = PartRequest.WEB_ADDRESS, message = "El enlace debe empezar por https:// o http://")
		String url) {

	static final String WEB_ADDRESS = "(?i)https?://[^\\s/]\\S*";

	public PartRequest {
		brand = blankToNull(brand);
		name = blankToNull(name);
		url = blankToNull(url);
	}

	private static String blankToNull(String value) {
		return value == null || value.isBlank() ? null : value.strip();
	}
}
