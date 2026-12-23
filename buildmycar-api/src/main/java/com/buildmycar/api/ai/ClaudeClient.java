package com.buildmycar.api.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.errors.AnthropicException;
import com.anthropic.errors.AnthropicServiceException;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.OutputConfig;
import com.anthropic.models.messages.StopReason;
import com.anthropic.models.messages.StructuredMessage;
import com.anthropic.models.messages.StructuredMessageCreateParams;
import com.anthropic.models.messages.StructuredOutputConfig;

/** Claude, de Anthropic. */
@Component
class ClaudeClient implements AiClient {

	private static final Logger log = LoggerFactory.getLogger(ClaudeClient.class);

	/** Incluye lo que el modelo razona antes de responder. */
	private static final long MAX_TOKENS = 16_000;

	private final AiProperties properties;
	private final AnthropicClient client;

	ClaudeClient(AiProperties properties) {
		this.properties = properties;
		this.client = properties.isConfigured() ? connect(properties) : null;
	}

	private static AnthropicClient connect(AiProperties properties) {
		AnthropicOkHttpClient.Builder builder = AnthropicOkHttpClient.builder()
				.apiKey(properties.apiKey())
				.timeout(properties.timeout())
				.maxRetries(1);
		if (properties.baseUrl() != null && !properties.baseUrl().isBlank()) {
			builder.baseUrl(properties.baseUrl());
		}
		return builder.build();
	}

	@Override
	public boolean isAvailable() {
		return client != null;
	}

	@Override
	public <T> T ask(String instructions, String question, Class<T> answerType) {
		if (client == null) {
			throw new AiUnavailableException();
		}
		StructuredMessageCreateParams<T> params = MessageCreateParams.builder()
				.model(properties.model())
				.maxTokens(MAX_TOKENS)
				.system(instructions)
				.addUserMessage(question)
				.outputConfig(StructuredOutputConfig.<T>builder()
						.format(answerType)
						.effort(OutputConfig.Effort.MEDIUM)
						.build())
				.build();
		try {
			return read(client.messages().create(params));
		} catch (AnthropicServiceException ex) {
			// El código basta para saber qué pasa (401: clave incorrecta; 429: límite de la cuenta).
			log.error("La IA ha respondido con un error {} ({})", ex.statusCode(), ex.type().orElse(null));
			throw new AiUnavailableException();
		} catch (AnthropicException ex) {
			log.error("No se ha podido usar la respuesta de la IA: {}", ex.getClass().getSimpleName());
			throw new AiUnavailableException();
		}
	}

	private static <T> T read(StructuredMessage<T> message) {
		StopReason reason = message.stopReason().orElse(null);
		if (!StopReason.END_TURN.equals(reason)) {
			log.warn("La IA no ha completado la respuesta: {}", reason);
			throw new AiUnavailableException();
		}
		return message.content().stream()
				.flatMap(block -> block.text().stream())
				.reduce((earlier, last) -> last)
				.orElseThrow(AiUnavailableException::new)
				.text();
	}
}
