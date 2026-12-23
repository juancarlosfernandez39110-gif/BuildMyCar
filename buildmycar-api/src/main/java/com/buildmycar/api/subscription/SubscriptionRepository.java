package com.buildmycar.api.subscription;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Objects;
import java.util.Optional;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
class SubscriptionRepository {

	private final JdbcClient jdbc;

	SubscriptionRepository(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	Optional<StoredSubscription> find(Long userId) {
		return jdbc.sql("SELECT * FROM ai_subscriptions WHERE user_id = ?").param(userId)
				.query(SubscriptionRepository::read).optional();
	}

	/** Bloquea al usuario mientras guarda, para que dos avisos a la vez no se pisen. */
	@Transactional
	void save(Long userId, String token, StorePurchase purchase, Instant now) {
		jdbc.sql("SELECT id FROM users WHERE id = ? FOR UPDATE").param(userId).query(Long.class).single();
		Optional<StoredSubscription> previous = find(userId);
		int requests = previous.isPresent() && !startsMonth(previous.get(), purchase) ? previous.get().requests() : 0;
		String sql = previous.isPresent()
				? """
						UPDATE ai_subscriptions SET purchase_token = :token, plan = :plan, next_plan = :nextPlan,
						order_id = :orderId, access_until = :accessUntil, renews = :renews, requests = :requests,
						checked_at = :now
						WHERE user_id = :userId"""
				: """
						INSERT INTO ai_subscriptions
						(user_id, purchase_token, plan, next_plan, order_id, access_until, renews, requests, checked_at)
						VALUES (:userId, :token, :plan, :nextPlan, :orderId, :accessUntil, :renews, :requests, :now)""";
		try {
			jdbc.sql(sql)
					.param("userId", userId)
					.param("token", token)
					.param("plan", purchase.plan().name())
					.param("nextPlan", purchase.nextPlan() == null ? null : purchase.nextPlan().name())
					.param("orderId", purchase.orderId())
					.param("accessUntil", toUtc(purchase.accessUntil()))
					.param("renews", purchase.renews())
					.param("requests", requests)
					.param("now", toUtc(now))
					.update();
		} catch (DuplicateKeyException ex) {
			throw new PurchaseRejectedException(SubscriptionService.OTHER_ACCOUNT);
		}
	}

	/** La tienda ya no conoce la compra: termina el acceso, sin olvidar lo gastado. */
	void end(Long userId, Instant now) {
		jdbc.sql("UPDATE ai_subscriptions SET access_until = NULL, renews = FALSE, checked_at = ? WHERE user_id = ?")
				.params(toUtc(now), userId).update();
	}

	/** Un pago nuevo que alarga la fecha. Pedir un cambio de plan para más adelante no la alarga. */
	private static boolean startsMonth(StoredSubscription previous, StorePurchase purchase) {
		return !Objects.equals(previous.orderId(), purchase.orderId()) && purchase.accessUntil() != null
				&& (previous.accessUntil() == null || purchase.accessUntil().isAfter(previous.accessUntil()));
	}

	/** En una sola orden: así, muchas peticiones a la vez tampoco superan el límite. */
	boolean count(Long userId, int limit) {
		return jdbc.sql("UPDATE ai_subscriptions SET requests = requests + 1 WHERE user_id = ? AND requests < ?")
				.params(userId, limit).update() == 1;
	}

	/** Si entretanto ha empezado otro mes, no hay nada que devolver. */
	void giveBack(Long userId, String orderId) {
		jdbc.sql("""
				UPDATE ai_subscriptions SET requests = requests - 1
				WHERE user_id = ? AND order_id <=> ? AND requests > 0""").params(userId, orderId).update();
	}

	private static StoredSubscription read(ResultSet row, int number) throws SQLException {
		return new StoredSubscription(row.getString("purchase_token"), Plan.valueOf(row.getString("plan")),
				toPlan(row.getString("next_plan")), row.getString("order_id"),
				fromUtc(row.getObject("access_until", LocalDateTime.class)), row.getBoolean("renews"),
				row.getInt("requests"), fromUtc(row.getObject("checked_at", LocalDateTime.class)));
	}

	private static Plan toPlan(String name) {
		return name == null ? null : Plan.valueOf(name);
	}

	private static LocalDateTime toUtc(Instant instant) {
		return instant == null ? null : LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
	}

	private static Instant fromUtc(LocalDateTime time) {
		return time == null ? null : time.toInstant(ZoneOffset.UTC);
	}
}
