package com.buildmycar.api.homologation;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.buildmycar.api.homologation.HomologationTopic.Paper;
import com.buildmycar.api.modification.ModificationCategory;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

/** Lee la guía de homologación. El formato se explica en documentation/homologation.md. */
final class HomologationFile {

	private static final JsonMapper JSON = JsonMapper.builder()
			.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			.build();

	private HomologationFile() {
	}

	static HomologationGuide parse(String content) {
		Content file;
		try {
			file = JSON.readValue(content, Content.class);
		} catch (JacksonException ex) {
			throw new IllegalStateException("Guía de homologación: " + ex.getOriginalMessage(), ex);
		}
		if (file.checkedOn() == null || isEmpty(file.sources()) || isEmpty(file.papers()) || isEmpty(file.topics())) {
			throw new IllegalStateException("Guía de homologación: faltan checkedOn, sources, papers o topics");
		}
		Map<String, Paper> papers = new HashMap<>();
		file.papers().forEach(paper -> papers.put(paper.id(), paper));

		Set<String> ids = new HashSet<>();
		Map<String, HomologationTopic> byWord = new HashMap<>();
		List<HomologationTopic> topics = file.topics().stream().map(entry -> {
			if (entry.id() == null || !ids.add(entry.id())) {
				throw error(entry, "falta el id o está repetido");
			}
			HomologationTopic topic = topic(entry, papers);
			for (String word : entry.words()) {
				String key = String.join(" ", HomologationGuide.wordsOf(word));
				HomologationTopic other = byWord.put(key, topic);
				// Repetida en el mismo apartado, como singular y plural, no molesta.
				if (key.isEmpty() || (other != null && other != topic)) {
					throw error(entry, "la palabra «" + word + "» está vacía o es de otro apartado");
				}
			}
			return topic;
		}).toList();
		return new HomologationGuide(new HomologationResponse(file.checkedOn(), file.sources(), topics), byWord);
	}

	private static HomologationTopic topic(Entry entry, Map<String, Paper> papers) {
		if (entry.title() == null || entry.category() == null || entry.level() == null || entry.summary() == null
				|| entry.codes() == null || entry.notes() == null || entry.papers() == null
				|| isEmpty(entry.words())) {
			throw error(entry, "faltan datos");
		}
		if (!papers.keySet().containsAll(entry.papers())) {
			throw error(entry, "hay un documento que no está en papers");
		}
		return new HomologationTopic(entry.id(), entry.title(), entry.category(), entry.level(), entry.codes(),
				entry.summary(), entry.notes(), entry.papers().stream().map(papers::get).toList());
	}

	private static boolean isEmpty(List<?> values) {
		return values == null || values.isEmpty();
	}

	private static IllegalStateException error(Entry entry, String problem) {
		return new IllegalStateException("Guía de homologación, apartado «" + entry.id() + "»: " + problem);
	}

	private record Content(LocalDate checkedOn, List<HomologationResponse.Source> sources, List<Paper> papers,
			List<Entry> topics) {
	}

	private record Entry(String id, String title, ModificationCategory category, HomologationLevel level,
			List<String> codes, List<String> papers, String summary, List<String> notes, List<String> words) {
	}
}
