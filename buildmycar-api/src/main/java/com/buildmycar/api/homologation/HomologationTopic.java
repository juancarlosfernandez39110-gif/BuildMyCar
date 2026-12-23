package com.buildmycar.api.homologation;

import java.util.List;

import com.buildmycar.api.modification.ModificationCategory;

/** Orientación para un tipo de pieza. {@code codes} son los códigos de reforma del Manual de Reformas de Vehículos. */
public record HomologationTopic(String id, String title, ModificationCategory category, HomologationLevel level,
		List<String> codes, String summary, List<String> notes, List<Paper> papers) {

	/** Documento que suele pedir la ITV y quién lo hace. */
	public record Paper(String id, String name, String help) {
	}
}
