package com.buildmycar.api.ai;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

/** Respuesta que se pide a la IA al resumir. */
record SummaryAnswer(
		@JsonPropertyDescription("Resumen en español, en 2 o 3 párrafos cortos de texto sin formato")
		String summary) {
}
