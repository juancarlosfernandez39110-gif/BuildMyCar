package com.buildmycar.api.homologation;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

/** La guía y las palabras que relacionan el nombre de una pieza con su apartado. */
final class HomologationGuide {

	private final HomologationResponse content;
	private final Map<String, HomologationTopic> byWord;
	private final int longestWord;

	HomologationGuide(HomologationResponse content, Map<String, HomologationTopic> byWord) {
		this.content = content;
		this.byWord = Map.copyOf(byWord);
		this.longestWord = byWord.keySet().stream().mapToInt(word -> word.split(" ").length).max().orElse(0);
	}

	HomologationResponse content() {
		return content;
	}

	/**
	 * Apartado de una pieza según su nombre. En español lo que es la pieza va delante («reloj de presión de turbo»), así
	 * que gana la primera palabra reconocida y, si varias empiezan en el mismo sitio, la más larga.
	 */
	Optional<HomologationTopic> topicOf(String name) {
		List<String> words = wordsOf(name);
		for (int start = 0; start < words.size(); start++) {
			for (int end = Math.min(words.size(), start + longestWord); end > start; end--) {
				HomologationTopic topic = byWord.get(String.join(" ", words.subList(start, end)));
				if (topic != null) {
					return Optional.of(topic);
				}
			}
		}
		return Optional.empty();
	}

	/** Palabras en minúsculas, sin tildes ni plurales, para que «Pinzas» y «pinza» sean iguales. */
	static List<String> wordsOf(String text) {
		String plain = Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
				.toLowerCase(Locale.ROOT);
		return Stream.of(plain.split("[^a-z0-9]+")).filter(word -> !word.isEmpty())
				.map(HomologationGuide::root).toList();
	}

	/** Quita la «s» y la «e» finales: «muelles» y «muelle» quedan igual, y también «separadores» y «separador». */
	private static String root(String word) {
		return word.length() > 3 ? word.replaceFirst("e?s?$", "") : word;
	}
}
