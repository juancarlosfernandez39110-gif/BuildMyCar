package com.buildmycar.api.subscription;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.http.HttpClient;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;

/** Google Play, a través de su API para desarrolladores. */
@Component
class GooglePlayStore implements Store {

	private static final Logger log = LoggerFactory.getLogger(GooglePlayStore.class);

	private static final String SCOPE = "https://www.googleapis.com/auth/androidpublisher";
	private static final String PURCHASES = "/androidpublisher/v3/applications/{packageName}/purchases";

	/** Una suscripción cancelada sigue dando acceso hasta la fecha pagada. */
	private static final Set<String> WITH_ACCESS = Set.of("SUBSCRIPTION_STATE_ACTIVE",
			"SUBSCRIPTION_STATE_IN_GRACE_PERIOD", "SUBSCRIPTION_STATE_CANCELED");
	private static final Set<Integer> UNKNOWN_PURCHASE = Set.of(400, 404, 410);

	private final SubscriptionProperties properties;
	private final GoogleCredentials credentials;
	private final RestClient client;

	GooglePlayStore(SubscriptionProperties properties) {
		this.properties = properties;
		this.credentials = properties.hasStore() ? readCredentials(properties.credentials()) : null;
		JdkClientHttpRequestFactory requests = new JdkClientHttpRequestFactory(
				HttpClient.newBuilder().connectTimeout(properties.timeout()).build());
		requests.setReadTimeout(properties.timeout());
		this.client = RestClient.builder().baseUrl(properties.baseUrl()).requestFactory(requests).build();
	}

	private static GoogleCredentials readCredentials(String file) {
		try (InputStream input = Files.newInputStream(Path.of(file))) {
			return ServiceAccountCredentials.fromStream(input).createScoped(SCOPE);
		} catch (IOException ex) {
			throw new UncheckedIOException("No se puede leer el archivo de GOOGLE_PLAY_CREDENTIALS", ex);
		}
	}

	@Override
	public boolean isAvailable() {
		return credentials != null;
	}

	@Override
	public Optional<StorePurchase> find(String purchaseToken) {
		try {
			return call(() -> client.get()
					.uri(PURCHASES + "/subscriptionsv2/tokens/{token}", properties.packageName(), purchaseToken)
					.headers(headers -> headers.setBearerAuth(accessToken()))
					.retrieve()
					.body(Purchase.class))
					.flatMap(this::toStorePurchase);
		} catch (UnknownPurchaseException ex) {
			return Optional.empty();
		}
	}

	@Override
	public void acknowledge(Plan plan, String purchaseToken) {
		String productId = properties.plans().get(plan).productId();
		try {
			call(() -> client.post()
					.uri(PURCHASES + "/subscriptions/{productId}/tokens/{token}:acknowledge",
							properties.packageName(), productId, purchaseToken)
					.headers(headers -> headers.setBearerAuth(accessToken()))
					.contentType(MediaType.APPLICATION_JSON)
					.body(Map.of())
					.retrieve()
					.toBodilessEntity());
		} catch (UnknownPurchaseException ex) {
			throw new StoreUnavailableException();
		}
	}

	private String accessToken() {
		try {
			credentials.refreshIfExpired();
			return credentials.getAccessToken().getTokenValue();
		} catch (IOException ex) {
			log.error("Google no acepta la cuenta de servicio: {}", ex.getClass().getSimpleName());
			throw new StoreUnavailableException();
		}
	}

	private static <T> Optional<T> call(Supplier<T> request) {
		try {
			return Optional.ofNullable(request.get());
		} catch (RestClientResponseException ex) {
			int status = ex.getStatusCode().value();
			if (UNKNOWN_PURCHASE.contains(status)) {
				throw new UnknownPurchaseException();
			}
			// El código basta para saber qué pasa (401 o 403: faltan permisos en Google Play Console).
			log.error("Google Play ha respondido con un error {}", status);
			throw new StoreUnavailableException();
		} catch (RestClientException ex) {
			log.error("No se ha podido hablar con Google Play: {}", ex.getClass().getSimpleName());
			throw new StoreUnavailableException();
		}
	}

	/** Tras un cambio de plan hay varios productos: cuenta el que da acceso hasta más tarde. */
	private Optional<StorePurchase> toStorePurchase(Purchase purchase) {
		boolean access = WITH_ACCESS.contains(purchase.subscriptionState());
		return Optional.ofNullable(purchase.lineItems()).orElse(List.of()).stream()
				.filter(item -> properties.planOf(item.productId()).isPresent())
				.max(Comparator.comparing(LineItem::expiryTime, Comparator.nullsFirst(Comparator.naturalOrder())))
				.map(item -> new StorePurchase(accountOf(purchase), properties.planOf(item.productId()).orElseThrow(),
						nextPlan(item), item.latestSuccessfulOrderId(), access ? item.expiryTime() : null,
						!"SUBSCRIPTION_STATE_CANCELED".equals(purchase.subscriptionState()),
						"ACKNOWLEDGEMENT_STATE_ACKNOWLEDGED".equals(purchase.acknowledgementState())));
	}

	private Plan nextPlan(LineItem item) {
		return item.deferredItemReplacement() == null ? null
				: properties.planOf(item.deferredItemReplacement().productId()).orElse(null);
	}

	/** Quien vuelve a suscribirse desde Google Play, sin pasar por la app, solo consta en la compra anterior. */
	private static String accountOf(Purchase purchase) {
		Account account = purchase.externalAccountIdentifiers();
		if ((account == null || account.obfuscatedExternalAccountId() == null)
				&& purchase.outOfAppPurchaseContext() != null) {
			account = purchase.outOfAppPurchaseContext().expiredExternalAccountIdentifiers();
		}
		return account == null ? null : account.obfuscatedExternalAccountId();
	}

	private static class UnknownPurchaseException extends RuntimeException {
	}

	/** Parte que se usa de SubscriptionPurchaseV2, con los nombres de Google. */
	record Purchase(String subscriptionState, String acknowledgementState, List<LineItem> lineItems,
			Account externalAccountIdentifiers, OutOfAppContext outOfAppPurchaseContext) {
	}

	record LineItem(String productId, Instant expiryTime, String latestSuccessfulOrderId,
			Replacement deferredItemReplacement) {
	}

	record Replacement(String productId) {
	}

	record Account(String obfuscatedExternalAccountId) {
	}

	record OutOfAppContext(Account expiredExternalAccountIdentifiers) {
	}
}
