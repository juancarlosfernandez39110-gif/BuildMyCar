package com.buildmycar.api.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.jayway.jsonpath.JsonPath;
import com.sun.net.httpserver.HttpServer;

/** Habla con un servidor local que imita a Anthropic, sin clave real ni coste. */
class ClaudeClientTests {

	private static final String PLAN = "{\\\"advice\\\":\\\"Frenos primero\\\","
			+ "\\\"choices\\\":[{\\\"partId\\\":7,\\\"quantity\\\":2,\\\"reason\\\":\\\"Frenan más\\\"}]}";

	private final AtomicReference<String> received = new AtomicReference<>();
	private HttpServer server;
	private volatile int status = 200;
	private volatile String response;

	@BeforeEach
	void start() throws IOException {
		server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
		server.createContext("/v1/messages", exchange -> {
			received.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
			byte[] body = response.getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "application/json");
			exchange.sendResponseHeaders(status, body.length);
			exchange.getResponseBody().write(body);
			exchange.close();
		});
		server.start();
	}

	@AfterEach
	void stop() {
		server.stop(0);
	}

	@Test
	void sendsTheQuestionAndReadsTheAnswer() {
		response = message("end_turn", PLAN);

		PlanAnswer answer = client("clave").ask("instrucciones", "pregunta", PlanAnswer.class);

		assertThat(answer.advice()).isEqualTo("Frenos primero");
		assertThat(answer.choices()).containsExactly(new PlanAnswer.Choice(7, 2, "Frenan más"));
		String request = received.get();
		assertThat(JsonPath.<String>read(request, "$.model")).isEqualTo("claude-opus-5-6");
		assertThat(JsonPath.<String>read(request, "$.system")).isEqualTo("instrucciones");
		assertThat(JsonPath.<String>read(request, "$.messages[0].content")).isEqualTo("pregunta");
		assertThat(JsonPath.<String>read(request, "$.output_config.format.type")).isEqualTo("json_schema");
		assertThat(JsonPath.<String>read(request, "$.output_config.effort")).isEqualTo("medium");
	}

	@ParameterizedTest
	@ValueSource(strings = { "max_tokens", "refusal", "schema_enforcement_failed" })
	void incompleteAnswersAreNotUsed(String reason) {
		response = message(reason, "{\\\"advice\\\":\\\"a med");

		assertThatThrownBy(() -> client("clave").ask("i", "p", PlanAnswer.class))
				.isInstanceOf(AiUnavailableException.class);
	}

	@Test
	void unreadableAnswersAreNotUsed() {
		response = message("end_turn", "esto no es JSON");

		assertThatThrownBy(() -> client("clave").ask("i", "p", PlanAnswer.class))
				.isInstanceOf(AiUnavailableException.class);
	}

	@Test
	void serviceErrorsDoNotRevealDetails() {
		status = 401;
		response = """
				{"type": "error", "error": {"type": "authentication_error", "message": "invalid x-api-key"}}""";

		assertThatThrownBy(() -> client("clave").ask("i", "p", PlanAnswer.class))
				.isInstanceOf(AiUnavailableException.class)
				.hasMessageNotContaining("api-key");
	}

	@Test
	void withoutKeyItIsNotAvailable() {
		assertThat(client(" ").isAvailable()).isFalse();
		assertThat(client("clave").isAvailable()).isTrue();
	}

	private ClaudeClient client(String key) {
		return new ClaudeClient(new AiProperties(key, "claude-opus-5-6", 20, Duration.ofSeconds(5),
				"http://127.0.0.1:" + server.getAddress().getPort()));
	}

	private static String message(String stopReason, String text) {
		return """
				{"id": "msg_1", "type": "message", "role": "assistant", "model": "claude-opus-5-6",
				 "content": [{"type": "thinking", "thinking": "", "signature": "x"},
				             {"type": "text", "text": "%s"}],
				 "stop_reason": "%s", "stop_sequence": null,
				 "usage": {"input_tokens": 10, "output_tokens": 10}}""".formatted(text, stopReason);
	}
}
