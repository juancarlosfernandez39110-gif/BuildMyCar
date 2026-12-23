package com.buildmycar.api.homologation;

import java.util.List;

import com.buildmycar.api.modification.ModificationCategory;

/** Orientación para cada modificación de un proyecto, sin las descartadas. */
public record ProjectHomologationResponse(List<Item> modifications) {

	/** {@code topic} es null si la guía no reconoce la modificación. */
	public record Item(Long modificationId, String name, ModificationCategory category, HomologationTopic topic) {
	}
}
