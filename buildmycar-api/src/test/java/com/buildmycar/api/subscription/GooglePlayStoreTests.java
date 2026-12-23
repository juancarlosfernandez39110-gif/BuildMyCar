package com.buildmycar.api.subscription;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPairGenerator;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/** Habla con un servidor local que imita a Google, con una clave creada para la prueba. */
class GooglePlayStoreTests {

	private static final String PURCHASES = "/androidpublisher/v3/applications/com.buildmycar.app/purchases";

	@TempDir
	private Path folder;

	private final List<String> received = new ArrayList<>();
	private HttpServer server;
	private volatile int status = 200;
	private volatile String response = "{}";

	@BeforeEach
	void start() throws IOException {
		server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
		server.createContext("/token", exchange -> answer(exchange, 200,
				"{\"access_token\": \"acceso\", \"expires_in\": 3600, \"token_type\": \"Bearer\"}"));
		server.createContext("/androidpublisher", exchange -> {
			received.add(exchange.getRequestMethod() + " " + exchange.getRequestURI() + " "
					+ exchange.getRequestHeaders().getFirst("Authorization"));
			answer(exchange, status, response);
		});
		server.start();
	}

	@AfterEach
	void stop() {
		server.stop(0);
	}

	@Test
	void readsAPaidPurchase() throws Exception {
		response = purchase("SUBSCRIPTION_STATE_ACTIVE", """
				{"productId": "ai_basic", "expiryTime": "2027-01-23T10:00:00.123Z",
				 "latestSuccessfulOrderId": "GPA.1", "autoRenewingPlan": {"autoRenewEnabled": true}}""");

		assertThat(store().find("la-compra")).contains(new StorePurchase("cuenta", Plan.BASIC, null, "GPA.1",
				Instant.parse("2027-01-23T10:00:00.123Z"), true, false));
		assertThat(received).containsExactly("GET " + PURCHASES + "/subscriptionsv2/tokens/la-compra Bearer acceso");
	}

	@ParameterizedTest
	@CsvSource({ "ACTIVE,true,true", "IN_GRACE_PERIOD,true,true", "CANCELED,true,false", "ON_HOLD,false,true",
			"PAUSED,false,true", "EXPIRED,false,true", "PENDING,false,true" })
	void onlySomeStatesGiveAccess(String state, boolean access, boolean renews) throws Exception {
		response = purchase("SUBSCRIPTION_STATE_" + state,
				"{\"productId\": \"ai_basic\", \"expiryTime\": \"2027-01-23T10:00:00Z\"}");

		StorePurchase purchase = store().find("t").orElseThrow();

		assertThat(purchase.accessUntil() != null).isEqualTo(access);
		assertThat(purchase.renews()).isEqualTo(renews);
	}

	@Test
	void planChangeKeepsTheCurrentPlanUntilItRenews() throws Exception {
		response = purchase("SUBSCRIPTION_STATE_ACTIVE", """
				{"productId": "ai_basic"},
				{"productId": "ai_premium", "expiryTime": "2027-01-23T10:00:00Z",
				 "deferredItemReplacement": {"productId": "ai_basic"}}""");
		assertThat(store().find("t").orElseThrow()).extracting(StorePurchase::plan, StorePurchase::nextPlan)
				.containsExactly(Plan.PREMIUM, Plan.BASIC);

		response = purchase("SUBSCRIPTION_STATE_ACTIVE", """
				{"productId": "ai_premium", "expiryTime": "2027-01-23T10:00:00Z"},
				{"productId": "ai_basic", "expiryTime": "2027-02-23T10:00:00Z"}""");
		assertThat(store().find("t").orElseThrow()).extracting(StorePurchase::plan, StorePurchase::nextPlan)
				.containsExactly(Plan.BASIC, null);
	}

	@Test
	void purchaseMadeInGooglePlayIsLinkedByThePreviousOne() throws Exception {
		response = """
				{"subscriptionState": "SUBSCRIPTION_STATE_ACTIVE", "lineItems": [{"productId": "ai_basic"}],
				 "outOfAppPurchaseContext": {"expiredExternalAccountIdentifiers":
				 {"obfuscatedExternalAccountId": "de-antes"}}}""";

		assertThat(store().find("t").orElseThrow().accountId()).isEqualTo("de-antes");
	}

	@Test
	void otherProductsAreNotAPlan() throws Exception {
		response = purchase("SUBSCRIPTION_STATE_ACTIVE", "{\"productId\": \"otro\"}");

		assertThat(store().find("t")).isEmpty();
	}

	@ParameterizedTest
	@ValueSource(ints = { 400, 404, 410 })
	void unknownPurchasesAreEmpty(int code) throws Exception {
		status = code;

		assertThat(store().find("t")).isEmpty();
	}

	@ParameterizedTest
	@ValueSource(ints = { 401, 403, 500 })
	void otherErrorsMeanTheStoreIsUnavailable(int code) throws Exception {
		status = code;
		GooglePlayStore store = store();

		assertThatThrownBy(() -> store.find("t")).isInstanceOf(StoreUnavailableException.class);
		assertThatThrownBy(() -> store.acknowledge(Plan.BASIC, "t")).isInstanceOf(StoreUnavailableException.class);
	}

	@Test
	void acknowledgesTheProductOfThePlan() throws Exception {
		store().acknowledge(Plan.PREMIUM, "la-compra");

		assertThat(received).containsExactly(
				"POST " + PURCHASES + "/subscriptions/ai_premium/tokens/la-compra:acknowledge Bearer acceso");
	}

	@Test
	void withoutCredentialsThereIsNoStore() {
		assertThat(new GooglePlayStore(properties("")).isAvailable()).isFalse();
	}

	private GooglePlayStore store() throws Exception {
		KeyPairGenerator keys = KeyPairGenerator.getInstance("RSA");
		keys.initialize(2048);
		String key = Base64.getEncoder().encodeToString(keys.generateKeyPair().getPrivate().getEncoded());
		Path file = Files.writeString(folder.resolve("cuenta.json"), """
				{"type": "service_account", "project_id": "prueba", "private_key_id": "1", "client_id": "1",
				 "client_email": "prueba@example.com", "token_uri": "%s/token",
				 "private_key": "-----BEGIN PRIVATE KEY-----\\n%s\\n-----END PRIVATE KEY-----\\n"}"""
				.formatted(url(), key));
		GooglePlayStore store = new GooglePlayStore(properties(file.toString()));
		assertThat(store.isAvailable()).isTrue();
		return store;
	}

	private SubscriptionProperties properties(String credentials) {
		return new SubscriptionProperties(true, Map.of(Plan.BASIC, new PlanProperties("ai_basic", 30),
				Plan.PREMIUM, new PlanProperties("ai_premium", 70)), credentials, "com.buildmycar.app",
				Duration.ofSeconds(5), url());
	}

	private String url() {
		return "http://127.0.0.1:" + server.getAddress().getPort();
	}

	private static String purchase(String state, String lineItems) {
		return """
				{"kind": "androidpublisher#subscriptionPurchaseV2", "subscriptionState": "%s",
				 "acknowledgementState": "ACKNOWLEDGEMENT_STATE_PENDING", "lineItems": [%s],
				 "externalAccountIdentifiers": {"obfuscatedExternalAccountId": "cuenta"}}"""
				.formatted(state, lineItems);
	}

	private static void answer(HttpExchange exchange, int status, String text) throws IOException {
		exchange.getRequestBody().readAllBytes();
		byte[] body = text.getBytes(StandardCharsets.UTF_8);
		exchange.getResponseHeaders().add("Content-Type", "application/json");
		exchange.sendResponseHeaders(status, body.length);
		exchange.getResponseBody().write(body);
		exchange.close();
	}
}
