package com.buildmycar.api.part;

import org.springframework.data.jpa.domain.Specification;

import com.buildmycar.api.modification.ModificationCategory;

/** Condiciones del buscador. MySQL compara sin distinguir mayúsculas ni tildes. */
final class PartSpecifications {

	private static final char ESCAPE = '!';

	private PartSpecifications() {
	}

	static Specification<Part> ownedBy(Long userId) {
		return (part, query, cb) -> cb.equal(part.get("userId"), userId);
	}

	static Specification<Part> official() {
		return (part, query, cb) -> cb.isNull(part.get("userId"));
	}

	static Specification<Part> inCategory(ModificationCategory category) {
		return (part, query, cb) -> cb.equal(part.get("category"), category);
	}

	/** La palabra aparece en la marca o en el nombre. */
	static Specification<Part> contains(String word) {
		String pattern = "%" + word.replaceAll("[!%_]", ESCAPE + "$0") + "%";
		return (part, query, cb) -> cb.or(
				cb.like(part.get("brand"), pattern, ESCAPE),
				cb.like(part.get("name"), pattern, ESCAPE));
	}
}
