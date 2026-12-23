package com.buildmycar.api.modification;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** Datos de una modificación, tanto al crearla como al editarla. Los costes son por unidad. */
@ActualCostMatchesStatus
public record ModificationRequest(
		@NotBlank(message = "El nombre es obligatorio")
		@Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
		String name,

		@NotNull(message = "La categoría es obligatoria")
		ModificationCategory category,

		@NotNull(message = "El estado es obligatorio")
		ModificationStatus status,

		@Min(value = 1, message = "La cantidad debe ser al menos 1")
		@Max(value = 9999, message = "La cantidad no puede superar 9999")
		Integer quantity,

		@NotNull(message = "El coste previsto es obligatorio")
		@PositiveOrZero(message = "El coste previsto no puede ser negativo")
		@Digits(integer = 8, fraction = 2, message = "El coste previsto admite hasta 8 cifras y 2 decimales")
		BigDecimal plannedCost,

		@PositiveOrZero(message = "El coste real no puede ser negativo")
		@Digits(integer = 8, fraction = 2, message = "El coste real admite hasta 8 cifras y 2 decimales")
		BigDecimal actualCost) {

	public ModificationRequest {
		name = name == null ? null : name.strip();
		quantity = quantity == null ? 1 : quantity;
	}
}
