package com.buildmycar.api.social;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import org.springframework.stereotype.Repository;

/** Listas de builds visibles para los demás, del último compartido al primero. */
@Repository
class BuildSearch {

	private static final String VISIBLE = """
			SELECT new com.buildmycar.api.social.BuildSummary(
				p.id, p.name, c.brand, c.model, c.year, o.username, p.coverPhotoId)
			FROM SharedBuild b
			JOIN Project p ON p.id = b.projectId
			JOIN Car c ON c.id = p.carId
			JOIN Profile o ON o.userId = c.userId
			WHERE b.removedAt IS NULL AND o.removedAt IS NULL""";

	private static final String ORDER = " ORDER BY b.sharedAt DESC, p.id DESC";

	private final EntityManager entityManager;

	BuildSearch(EntityManager entityManager) {
		this.entityManager = entityManager;
	}

	List<BuildSummary> ofUser(Long userId) {
		return entityManager.createQuery(VISIBLE + " AND o.userId = :userId" + ORDER, BuildSummary.class)
				.setParameter("userId", userId)
				.getResultList();
	}

	/**
	 * Builds de otros usuarios con el mismo coche. Un modelo vale también si amplía al otro con más palabras: «Golf» y
	 * «Golf GTI», pero no «A4» y «A45». La base de datos no distingue mayúsculas ni tildes.
	 */
	List<BuildSummary> sameModel(String brand, String model, Long viewerId, int limit) {
		return entityManager.createQuery(VISIBLE + """
				 AND o.userId <> :viewerId AND c.brand = :brand
				AND (SUBSTRING(CONCAT(:model, ' '), 1, LENGTH(c.model) + 1) = CONCAT(c.model, ' ')
					OR SUBSTRING(CONCAT(c.model, ' '), 1, LENGTH(:model) + 1) = CONCAT(:model, ' '))""" + ORDER, BuildSummary.class)
				.setParameter("viewerId", viewerId)
				.setParameter("brand", brand)
				.setParameter("model", model)
				.setMaxResults(limit)
				.getResultList();
	}

	/** Todas las palabras deben aparecer, en cualquier orden, en el proyecto, el coche o el nombre de usuario. */
	List<BuildSummary> containing(List<String> words, int limit) {
		StringBuilder jpql = new StringBuilder(VISIBLE);
		for (int i = 0; i < words.size(); i++) {
			jpql.append(" AND CONCAT(p.name, ' ', c.brand, ' ', c.model, ' ', o.username) LIKE :word")
					.append(i).append(" ESCAPE '!'");
		}
		TypedQuery<BuildSummary> query = entityManager.createQuery(jpql + ORDER, BuildSummary.class);
		for (int i = 0; i < words.size(); i++) {
			query.setParameter("word" + i, "%" + words.get(i).replaceAll("[!%_]", "!$0") + "%");
		}
		return query.setMaxResults(limit).getResultList();
	}
}
