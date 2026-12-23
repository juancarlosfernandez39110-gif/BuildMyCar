package com.buildmycar.api.part;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.buildmycar.api.modification.ModificationCategory;

class CatalogFileTests {

	@Test
	void readsAFileSavedByExcelInSpanish() {
		String content = "\uFEFF" + CatalogFile.HEADER + "\r\n"
				+ "Brembo;Disco de freno;BRAKES;64,37;23/12/2026;https://example.com/disco\r\n"
				+ "OZ;\"Llanta 17\"\"; negra\";WHEELS;440;;\r\n"
				+ ";;;;;\r\n";

		assertThat(CatalogFile.parse(content)).containsExactly(
				new CatalogRow("Brembo", "Disco de freno", ModificationCategory.BRAKES, new BigDecimal("64.37"),
						LocalDate.of(2026, 12, 23), "https://example.com/disco"),
				new CatalogRow("OZ", "Llanta 17\"; negra", ModificationCategory.WHEELS, new BigDecimal("440"), null,
						null));
	}

	@ParameterizedTest
	@ValueSource(strings = {
			";Disco;BRAKES;10;;",
			"Brembo;;BRAKES;10;;",
			"Brembo;Disco;FRENOS;10;;",
			"Brembo;Disco;BRAKES;;;",
			"Brembo;Disco;BRAKES;1.200;;",
			"Brembo;Disco;BRAKES;1.200,50;;",
			"Brembo;Disco;BRAKES;-1;;",
			"Brembo;Disco;BRAKES;10;31/02/2026;",
			"Brembo;Disco;BRAKES;10;;javascript:alert(1)",
			"Brembo;Disco;BRAKES;10",
			"Brembo;\"Disco;BRAKES;10;;",
			"brembo;disco delantero;BRAKES;10;;" })
	void explainsWhichLineIsWrong(String line) {
		String content = CatalogFile.HEADER + "\nBrembo;Disco delantero;BRAKES;10;;\n" + line;

		assertThatThrownBy(() -> CatalogFile.parse(content)).hasMessageContaining("línea 3");
	}

	@ParameterizedTest
	@CsvSource({ "''", "marca;nombre", "brand;name;category;price;priceCheckedOn;url" })
	void aFileWithoutPartsNeverEmptiesTheCatalog(String content) {
		assertThatThrownBy(() -> CatalogFile.parse(content)).isInstanceOf(IllegalStateException.class);
	}

	@Test
	void rejectsAFileThatWouldLoseItsAccents() {
		byte[] ansi = "Suspensión".getBytes(StandardCharsets.ISO_8859_1);

		assertThatThrownBy(() -> CatalogLoader.decode(ansi)).hasMessageContaining("CSV UTF-8");
	}
}
