package com.buildmycar.api.ai;

/** La IA no ha dado una respuesta que se pueda usar. */
public class AiUnavailableException extends RuntimeException {

	AiUnavailableException() {
		this("Tu preparador virtual no ha podido responder. Inténtalo de nuevo en unos minutos");
	}

	AiUnavailableException(String message) {
		super(message);
	}
}
