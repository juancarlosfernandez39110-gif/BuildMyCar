package com.buildmycar.api.social;

import java.util.List;

import com.buildmycar.api.budget.BudgetTotals;

/** Builds de otros usuarios con el mismo coche. {@code hasMore} indica que hay más de los enviados. */
public record SimilarBuildsResponse(List<SimilarBuild> builds, boolean hasMore) {

	/**
	 * @param modifications nombres de las piezas, sin las descartadas
	 * @param budget null si el dueño no enseña los costes
	 */
	public record SimilarBuild(Long id, String name, String brand, String model, int year, String username,
			Long coverPhotoId, List<String> modifications, BudgetTotals budget) {
	}
}
