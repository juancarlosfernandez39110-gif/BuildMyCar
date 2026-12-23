package com.buildmycar.api.homologation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.core.io.ClassPathResource;

/** Comprueba la guía real, la que se publica. */
class HomologationFileTests {

	private final String content = read("catalog/homologation.json");
	private final HomologationGuide guide = HomologationFile.parse(content);

	@ParameterizedTest
	@CsvSource({
			"Eibach Muelles Pro-Kit E10, suspension, REFORM",
			"COILOVERS, suspension, REFORM",
			"Defi Reloj de presión de turbo, relojes, DEPENDS",
			"Foliatec Pintura para pinzas de freno, vinilo, NOT_REFORM",
			"Pinzas de freno, frenos, REFORM",
			"Kit de frenos delanteros, frenos, REFORM",
			"Pastillas delanteras, recambios-freno, DEPENDS",
			"Volante motor aligerado, embrague, REFORM",
			"Volante de ante, volante, DEPENDS",
			"Aceite de caja de cambios, mantenimiento, NOT_REFORM",
			"Filtro de aceite, mantenimiento, NOT_REFORM",
			"Filtro cónico, filtro-admision, DEPENDS",
			"Faros antiniebla, luces-adicionales, REFORM",
			"Barra entre torretas, torretas, NOT_REFORM",
			"Barra antivuelco, antivuelco, REFORM",
			"Quitar asientos traseros, plazas, REFORM",
			"Asientos baquet, asientos, REFORM" })
	void findsTheTopicOfAPart(String name, String topic, HomologationLevel level) {
		assertThat(guide.topicOf(name)).hasValueSatisfying(found -> {
			assertThat(found.id()).isEqualTo(topic);
			assertThat(found.level()).isEqualTo(level);
		});
	}

	@ParameterizedTest
	@CsvSource({ "Ambientador de pino", "Turbosmart", "'   '", "Pieza" })
	void doesNotGuessWhatItDoesNotKnow(String name) {
		assertThat(guide.topicOf(name)).isEmpty();
	}

	@Test
	void knowsEveryPartOfTheCatalog() {
		List<String> unknown = read("catalog/parts.csv").lines().skip(1)
				.map(line -> line.split(";")).map(values -> values[0] + " " + values[1])
				.filter(name -> guide.topicOf(name).isEmpty()).toList();

		assertThat(unknown).isEmpty();
	}

	/** Una reforma siempre pide papeles, y lo que no lo es, ninguno. */
	@Test
	void papersMatchTheLevel() {
		assertThat(guide.content().topics()).allSatisfy(topic -> {
			if (topic.level() == HomologationLevel.REFORM) {
				assertThat(topic.papers()).isNotEmpty();
				assertThat(topic.codes()).isNotEmpty();
			}
			if (topic.level() == HomologationLevel.NOT_REFORM) {
				assertThat(topic.papers()).isEmpty();
			}
		});
	}

	@Test
	void explainsWhatIsWrong() {
		assertThatThrownBy(() -> HomologationFile.parse("{}")).hasMessageContaining("faltan");
		assertThatThrownBy(() -> HomologationFile.parse(content.replace("\"id\": \"embrague\"", "\"id\": \"escape\"")))
				.hasMessageContaining("«escape»");
		assertThatThrownBy(() -> HomologationFile.parse(content.replace("\"coilover\"", "\"turbo\"")))
				.hasMessageContaining("«turbo»");
		assertThatThrownBy(() -> HomologationFile.parse(content.replace("\"id\": \"PROJECT\"", "\"id\": \"OTRO\"")))
				.hasMessageContaining("papers");
		assertThatThrownBy(() -> HomologationFile.parse(content.replaceFirst("\"REFORM\"", "\"QUIZAS\"")))
				.isInstanceOf(IllegalStateException.class);
	}

	private static String read(String path) {
		try {
			return new ClassPathResource(path).getContentAsString(StandardCharsets.UTF_8);
		} catch (IOException ex) {
			throw new IllegalStateException(ex);
		}
	}
}
