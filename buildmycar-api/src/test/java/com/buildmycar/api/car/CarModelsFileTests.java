package com.buildmycar.api.car;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CarModelsFileTests {

	@Test
	void groupsTheModelsOfAFileSavedByExcel() {
		String content = "\uFEFF" + CarModelsFile.HEADER + "\r\n"
				+ "Audi;A4;SEDAN\r\n"
				+ "SEAT;León;HATCHBACK\r\n"
				+ ";;\r\n"
				+ "Audi; TT ;COUPE\r\n";

		assertThat(CarModelsFile.parse(content)).containsExactly(
				new CarBrandResponse("Audi", List.of(new CarBrandResponse.Model("A4", CarBody.SEDAN),
						new CarBrandResponse.Model("TT", CarBody.COUPE))),
				new CarBrandResponse("SEAT", List.of(new CarBrandResponse.Model("León", CarBody.HATCHBACK))));
	}

	@ParameterizedTest
	@ValueSource(strings = { ";A3;HATCHBACK", "Audi;;HATCHBACK", "Audi;A3;BERLINA", "Audi;A3", "Audi;A3;SEDAN;x",
			"audi;a4;SEDAN" })
	void explainsWhichLineIsWrong(String line) {
		String content = CarModelsFile.HEADER + "\nAudi;A4;SEDAN\n" + line;

		assertThatThrownBy(() -> CarModelsFile.parse(content)).hasMessageContaining("línea 3");
	}

	@ParameterizedTest
	@ValueSource(strings = { "", "marca;modelo", CarModelsFile.HEADER })
	void rejectsAFileWithoutModels(String content) {
		assertThatThrownBy(() -> CarModelsFile.parse(content)).isInstanceOf(IllegalStateException.class);
	}

	@Test
	void rejectsAFileThatWouldLoseItsAccents() {
		byte[] ansi = (CarModelsFile.HEADER + "\nSEAT;León;HATCHBACK").getBytes(StandardCharsets.ISO_8859_1);

		assertThatThrownBy(() -> CarModelsFile.parse(new String(ansi, StandardCharsets.UTF_8)))
				.hasMessageContaining("CSV UTF-8");
	}
}
