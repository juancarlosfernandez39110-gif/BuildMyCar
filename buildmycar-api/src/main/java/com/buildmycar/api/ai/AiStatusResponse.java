package com.buildmycar.api.ai;

/** Permite avisar de que la IA no está activada antes de que el usuario escriba nada. */
public record AiStatusResponse(boolean available) {
}
