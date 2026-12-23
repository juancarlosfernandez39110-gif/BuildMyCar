package com.buildmycar.api.car;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Lee la lista de marcas y modelos en CSV separado por punto y coma, tal como lo guarda Excel en español.
 * El formato se explica en documentation/car-models.md.
 */
final class CarModelsFile {

	static final String HEADER = "brand;model;body";

	private static final int COLUMNS = HEADER.split(";").length;
	/** Los mismos límites que al guardar un coche, en CarRequest. */
	private static final int MAX_BRAND = 50;
	private static final int MAX_MODEL = 100;

	private CarModelsFile() {
	}

	/** Conserva el orden del archivo. */
	static List<CarBrandResponse> parse(String content) {
		if (content.contains("\uFFFD")) {
			throw error(1, "guarda el archivo como «CSV UTF-8» para no perder las tildes");
		}
		// Excel añade una marca invisible (BOM) al principio de los archivos UTF-8.
		String[] lines = content.replaceFirst("^\uFEFF", "").split("\\R");
		if (!lines[0].strip().equals(HEADER)) {
			throw error(1, "la primera línea debe ser " + HEADER);
		}
		Map<String, List<CarBrandResponse.Model>> brands = new LinkedHashMap<>();
		Set<String> keys = new HashSet<>();
		for (int i = 1; i < lines.length; i++) {
			// Excel guarda las filas vacías como una línea con solo separadores.
			if (lines[i].replace(";", "").isBlank()) {
				continue;
			}
			String[] values = lines[i].split(";", -1);
			if (values.length != COLUMNS) {
				throw error(i + 1, "debe tener " + COLUMNS + " columnas y tiene " + values.length);
			}
			String brand = text(i + 1, "brand", values[0], MAX_BRAND);
			String model = text(i + 1, "model", values[1], MAX_MODEL);
			if (!keys.add((brand + ";" + model).toLowerCase(Locale.ROOT))) {
				throw error(i + 1, "el modelo está repetido");
			}
			brands.computeIfAbsent(brand, key -> new ArrayList<>())
					.add(new CarBrandResponse.Model(model, body(i + 1, values[2].strip())));
		}
		if (brands.isEmpty()) {
			throw error(2, "no hay ningún modelo");
		}
		return brands.entrySet().stream()
				.map(entry -> new CarBrandResponse(entry.getKey(), List.copyOf(entry.getValue())))
				.toList();
	}

	private static String text(int line, String column, String value, int maxLength) {
		String text = value.strip();
		if (text.isEmpty() || text.length() > maxLength) {
			throw error(line, column + " es obligatorio y admite hasta " + maxLength + " caracteres");
		}
		return text;
	}

	private static CarBody body(int line, String value) {
		try {
			return CarBody.valueOf(value);
		} catch (IllegalArgumentException ex) {
			throw error(line, "la carrocería «" + value + "» no existe");
		}
	}

	private static IllegalStateException error(int line, String problem) {
		return new IllegalStateException("Lista de marcas y modelos, línea " + line + ": " + problem);
	}
}
