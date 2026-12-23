package com.buildmycar.api.subscription;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Suscripción del usuario del token. Quien decide si está pagada es la tienda, nunca la app.
 * Sin transacción, para no ocupar una conexión con la base de datos mientras responde la tienda.
 */
@Service
public class SubscriptionService {

	static final String OTHER_ACCOUNT = "Esta suscripción es de otra cuenta de BuildMyCar";

	private static final Logger log = LoggerFactory.getLogger(SubscriptionService.class);

	private final Store store;
	private final SubscriptionRepository subscriptions;
	private final SubscriptionProperties properties;

	SubscriptionService(Store store, SubscriptionRepository subscriptions, SubscriptionProperties properties) {
		this.store = store;
		this.subscriptions = subscriptions;
		this.properties = properties;
	}

	public boolean isRequired() {
		return properties.required();
	}

	/** Vacío si el servidor no está conectado con la tienda. */
	public Optional<StoreResponse> store(Long userId) {
		return store.isAvailable()
				? Optional.of(new StoreResponse(accountId(userId), Arrays.stream(Plan.values()).map(this::toOffer).toList()))
				: Optional.empty();
	}

	/** Vacío si no tiene una suscripción que dé acceso. */
	public Optional<SubscriptionResponse> find(Long userId) {
		return findActive(userId).map(this::toResponse);
	}

	SubscriptionResponse activate(Long userId, String purchaseToken) {
		if (!store.isAvailable()) {
			throw new StoreUnavailableException();
		}
		StorePurchase purchase = store.find(purchaseToken)
				.orElseThrow(() -> new PurchaseRejectedException("Google Play no reconoce esta compra"));
		if (purchase.accountId() != null && !purchase.accountId().equals(accountId(userId))) {
			throw new PurchaseRejectedException(OTHER_ACCOUNT);
		}
		if (purchase.accessUntil() == null || !Instant.now().isBefore(purchase.accessUntil())) {
			throw new PurchaseRejectedException("Esta suscripción no está pagada o ya ha terminado");
		}
		save(userId, purchaseToken, purchase);
		return find(userId).orElseThrow(StoreUnavailableException::new);
	}

	/**
	 * Gasta una petición antes de preguntar a la IA.
	 *
	 * @return lo que hay que ejecutar si la IA falla, para no cobrar al usuario una respuesta que no ha recibido
	 */
	public Runnable use(Long userId) {
		if (!properties.required()) {
			return () -> {
			};
		}
		StoredSubscription subscription = findActive(userId).orElseThrow(SubscriptionRequiredException::new);
		int limit = properties.monthlyLimit(subscription.plan());
		if (!subscriptions.count(userId, limit)) {
			throw new MonthlyLimitReachedException(limit, subscription.renews());
		}
		return () -> subscriptions.giveBack(userId, subscription.orderId());
	}

	private Optional<StoredSubscription> findActive(Long userId) {
		Optional<StoredSubscription> stored = subscriptions.find(userId);
		if (stored.isPresent() && store.isAvailable() && stored.get().needsCheck(Instant.now())) {
			check(userId, stored.get());
			stored = subscriptions.find(userId);
		}
		return stored.filter(subscription -> subscription.isActive(Instant.now()));
	}

	/** Si la tienda falla, quien tenía acceso lo conserva hasta la fecha que ya había pagado. */
	private void check(Long userId, StoredSubscription stored) {
		try {
			Optional<StorePurchase> purchase = store.find(stored.purchaseToken());
			if (purchase.isPresent()) {
				save(userId, stored.purchaseToken(), purchase.get());
			} else {
				subscriptions.end(userId, Instant.now());
			}
		} catch (StoreUnavailableException ex) {
			if (!stored.isActive(Instant.now())) {
				throw ex;
			}
			log.warn("Se mantiene una suscripción sin comprobar, porque Google Play no responde");
		}
	}

	/** Se confirma después de guardar: si algo falla antes, Google devuelve el dinero. */
	private void save(Long userId, String purchaseToken, StorePurchase purchase) {
		subscriptions.save(userId, purchaseToken, purchase, Instant.now());
		if (purchase.accessUntil() != null && !purchase.acknowledged()) {
			store.acknowledge(purchase.plan(), purchaseToken);
		}
	}

	private SubscriptionResponse toResponse(StoredSubscription subscription) {
		int limit = properties.monthlyLimit(subscription.plan());
		return new SubscriptionResponse(subscription.plan(), limit, Math.max(0, limit - subscription.requests()),
				subscription.accessUntil(), subscription.renews(), subscription.nextPlan());
	}

	private PlanOffer toOffer(Plan plan) {
		return new PlanOffer(plan, properties.plans().get(plan).productId(), properties.monthlyLimit(plan));
	}

	static String accountId(Long userId) {
		try {
			byte[] hash = MessageDigest.getInstance("SHA-256")
					.digest(("buildmycar-user-" + userId).getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(hash);
		} catch (NoSuchAlgorithmException ex) {
			throw new IllegalStateException(ex);
		}
	}
}
