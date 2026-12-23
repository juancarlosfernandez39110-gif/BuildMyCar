package com.buildmycar.api.part;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.buildmycar.api.modification.ModificationCategory;

/** {@code own} indica si es una pieza personal del usuario; las del catálogo son de solo lectura. */
public record PartResponse(Long id, String brand, String name, ModificationCategory category, BigDecimal price,
		LocalDate priceCheckedOn, String url, boolean own) {

	public static PartResponse from(Part part) {
		return new PartResponse(part.getId(), part.getBrand(), part.getName(), part.getCategory(), part.getPrice(),
				part.getPriceCheckedOn(), part.getUrl(), !part.isOfficial());
	}
}
