package com.buildmycar.api.ai;

import java.time.LocalDate;
import java.time.ZoneId;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Cuenta las peticiones de cada usuario, porque cada una cuesta dinero al propietario. */
@Component
class AiUsage {

	private static final ZoneId SPAIN = ZoneId.of("Europe/Madrid");

	private final JdbcClient jdbc;
	private final int dailyLimit;

	AiUsage(JdbcClient jdbc, AiProperties properties) {
		this.jdbc = jdbc;
		this.dailyLimit = properties.dailyLimit();
	}

	/** Se cuenta antes de preguntar: así, muchas peticiones a la vez tampoco superan el límite. */
	@Transactional
	void count(Long userId) {
		LocalDate today = LocalDate.now(SPAIN);
		jdbc.sql("""
				INSERT INTO ai_usage (user_id, used_on, requests) VALUES (?, ?, 0)
				ON DUPLICATE KEY UPDATE requests = requests""").params(userId, today).update();
		int counted = jdbc.sql("""
				UPDATE ai_usage SET requests = requests + 1
				WHERE user_id = ? AND used_on = ? AND requests < ?""").params(userId, today, dailyLimit).update();
		if (counted == 0) {
			throw new AiLimitReachedException(dailyLimit);
		}
	}
}
