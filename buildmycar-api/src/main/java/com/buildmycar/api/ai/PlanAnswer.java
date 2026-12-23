package com.buildmycar.api.ai;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

/** Respuesta que se pide a la IA al planificar. Solo elige piezas por su id: nunca escribe nombres ni precios. */
record PlanAnswer(
		@JsonPropertyDescription("Consejo general en español, de 2 a 4 frases, sin precios")
		String advice,
		@JsonPropertyDescription("Piezas elegidas, de más a menos prioritaria. Vacía si ninguna encaja")
		List<Choice> choices) {

	record Choice(
			@JsonPropertyDescription("Id de la pieza en la lista de piezas disponibles")
			long partId,
			@JsonPropertyDescription("Unidades necesarias, de 1 a 20")
			int quantity,
			@JsonPropertyDescription("Por qué ayuda al objetivo, en español y en una o dos frases, sin precios")
			String reason) {
	}
}
