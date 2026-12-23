package com.buildmycar.api.part;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;

import com.buildmycar.api.modification.ModificationCategory;

/** Una línea del archivo del catálogo. */
record CatalogRow(String brand, String name, ModificationCategory category, BigDecimal price,
		LocalDate priceCheckedOn, String url) {

	/** Marca y nombre identifican la pieza entre una carga y la siguiente. */
	static String key(String brand, String name) {
		return (brand + ";" + name).toLowerCase(Locale.ROOT);
	}
}
