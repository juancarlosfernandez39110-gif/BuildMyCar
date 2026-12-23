package com.buildmycar.api.social;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Código QR de un build. El código es al azar y no se puede adivinar: quien lo tiene ve el build sin cuenta. */
@Entity
@Table(name = "build_qr_codes")
public class BuildQr {

	private static final int RANDOM_BYTES = 16;
	private static final SecureRandom RANDOM = new SecureRandom();

	@Id
	private Long projectId;

	@Column(nullable = false, updatable = false, unique = true, length = 32)
	private String code;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	protected BuildQr() {
	}

	BuildQr(Long projectId) {
		byte[] random = new byte[RANDOM_BYTES];
		RANDOM.nextBytes(random);
		this.projectId = projectId;
		this.code = Base64.getUrlEncoder().withoutPadding().encodeToString(random);
		// MySQL guarda microsegundos: así la respuesta coincide siempre con lo guardado.
		this.createdAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
	}

	public Long getProjectId() {
		return projectId;
	}

	public String getCode() {
		return code;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
