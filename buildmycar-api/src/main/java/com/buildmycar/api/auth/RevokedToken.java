package com.buildmycar.api.auth;

import java.time.Instant;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Sesión cerrada por el usuario antes de que su token caducara. */
@Entity
@Table(name = "revoked_tokens")
public class RevokedToken {

	@Id
	@JdbcTypeCode(SqlTypes.CHAR)
	@Column(length = 36)
	private String tokenId;

	@Column(nullable = false)
	private Instant expiresAt;

	protected RevokedToken() {
	}
}
