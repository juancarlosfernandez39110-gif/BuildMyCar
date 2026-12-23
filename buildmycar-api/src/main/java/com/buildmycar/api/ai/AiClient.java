package com.buildmycar.api.ai;

/** Servicio de IA. Es el único punto que habría que cambiar para usar otro proveedor. */
public interface AiClient {

	boolean isAvailable();

	/**
	 * Envía una petición y espera la respuesta, con la forma de {@code answerType}.
	 *
	 * @throws AiUnavailableException si no se obtiene una respuesta completa
	 */
	<T> T ask(String instructions, String question, Class<T> answerType);
}
