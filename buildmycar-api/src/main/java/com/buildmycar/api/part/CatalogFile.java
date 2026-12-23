package com.buildmycar.api.part;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import com.buildmycar.api.modification.ModificationCategory;

/**
 * Lee el catálogo en CSV separado por punto y coma, tal como lo guarda Excel en español.
 * El formato se explica en documentation/catalog.md.
 */
final class CatalogFile {

	static final String HEADER = "brand;name;category;price;priceCheckedOn;url";

	private static final int COLUMNS = HEADER.split(";").length;
	private static final Pattern PRICE = Pattern.compile("\\d{1,8}([.,]\\d{1,2})?");
	private static final Pattern WEB_ADDRESS = Pattern.compile(PartRequest.WEB_ADDRESS);
	private static final DateTimeFormatter SPANISH_DATE = DateTimeFormatter.ofPattern("d/M/uuuu")
			.withResolverStyle(ResolverStyle.STRICT);

	private CatalogFile() {
	}

	static List<CatalogRow> parse(String content) {
		// Excel añade una marca invisible (BOM) al principio de los archivos UTF-8.
		String[] lines = content.replaceFirst("^\uFEFF", "").split("\\R");
		if (!lines[0].strip().equals(HEADER)) {
			throw error(1, "la primera línea debe ser " + HEADER);
		}
		List<CatalogRow> rows = new ArrayList<>();
		Set<String> keys = new HashSet<>();
		for (int i = 1; i < lines.length; i++) {
			// Excel guarda las filas vacías como una línea con solo separadores.
			if (lines[i].replace(";", "").isBlank()) {
				continue;
			}
			CatalogRow row = row(i + 1, split(i + 1, lines[i]));
			if (!keys.add(CatalogRow.key(row.brand(), row.name()))) {
				throw error(i + 1, "la pieza está repetida");
			}
			rows.add(row);
		}
		if (rows.isEmpty()) {
			throw error(2, "no hay ninguna pieza");
		}
		return rows;
	}

	private static CatalogRow row(int line, List<String> values) {
		if (values.size() != COLUMNS) {
			throw error(line, "debe tener " + COLUMNS + " columnas y tiene " + values.size());
		}
		return new CatalogRow(text(line, "brand", values.get(0), 30), text(line, "name", values.get(1), 60),
				category(line, values.get(2)), price(line, values.get(3)), date(line, values.get(4)),
				url(line, values.get(5)));
	}

	private static String text(int line, String column, String value, int maxLength) {
		if (value.isEmpty() || value.length() > maxLength) {
			throw error(line, column + " es obligatorio y admite hasta " + maxLength + " caracteres");
		}
		return value;
	}

	private static ModificationCategory category(int line, String value) {
		try {
			return ModificationCategory.valueOf(value);
		} catch (IllegalArgumentException ex) {
			throw error(line, "la categoría «" + value + "» no existe");
		}
	}

	private static BigDecimal price(int line, String value) {
		if (!PRICE.matcher(value).matches()) {
			throw error(line, "el precio «" + value + "» debe ser como 1200 o 1200,50, sin puntos de miles");
		}
		return new BigDecimal(value.replace(',', '.'));
	}

	/** Excel en español cambia las fechas a día/mes/año, así que se admiten las dos formas. */
	private static LocalDate date(int line, String value) {
		if (value.isEmpty()) {
			return null;
		}
		try {
			return value.contains("/") ? LocalDate.parse(value, SPANISH_DATE) : LocalDate.parse(value);
		} catch (DateTimeException ex) {
			throw error(line, "la fecha «" + value + "» debe ser como 2026-12-23 o 23/12/2026");
		}
	}

	private static String url(int line, String value) {
		if (value.isEmpty()) {
			return null;
		}
		if (value.length() > 500 || !WEB_ADDRESS.matcher(value).matches()) {
			throw error(line, "el enlace debe empezar por https:// o http:// y no superar los 500 caracteres");
		}
		return value;
	}

	/** Separa las columnas. Entre comillas puede haber punto y coma, y dos comillas seguidas valen por una. */
	private static List<String> split(int line, String text) {
		List<String> values = new ArrayList<>();
		StringBuilder value = new StringBuilder();
		boolean quoted = false;
		for (int i = 0; i < text.length(); i++) {
			char c = text.charAt(i);
			if (c == '"' && quoted && i + 1 < text.length() && text.charAt(i + 1) == '"') {
				value.append(c);
				i++;
			} else if (c == '"') {
				quoted = !quoted;
			} else if (c == ';' && !quoted) {
				values.add(value.toString().strip());
				value.setLength(0);
			} else {
				value.append(c);
			}
		}
		if (quoted) {
			throw error(line, "faltan unas comillas de cierre");
		}
		values.add(value.toString().strip());
		return values;
	}

	private static IllegalStateException error(int line, String problem) {
		return new IllegalStateException("Catálogo de piezas, línea " + line + ": " + problem);
	}
}
