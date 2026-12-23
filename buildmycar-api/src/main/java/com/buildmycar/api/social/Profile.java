package com.buildmycar.api.social;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.DynamicUpdate;

/** Perfil público de un usuario. Guarda solo lo que cambia: así una edición no deshace una retirada simultánea. */
@Entity
@Table(name = "profiles")
@DynamicUpdate
public class Profile {

	@Id
	private Long userId;

	@Column(nullable = false, unique = true, length = 20)
	private String username;

	@Column(length = 300)
	private String bio;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	/** Cuándo lo retiró la moderación; null si está visible. */
	private Instant removedAt;

	protected Profile() {
	}

	Profile(Long userId, ProfileRequest data) {
		this.userId = userId;
		// MySQL guarda microsegundos: así la respuesta coincide siempre con lo guardado.
		this.createdAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
		update(data);
	}

	void update(ProfileRequest data) {
		this.username = data.username();
		this.bio = data.bio();
	}

	void setRemoved(boolean removed) {
		this.removedAt = removed ? Instant.now().truncatedTo(ChronoUnit.MICROS) : null;
	}

	public Long getUserId() {
		return userId;
	}

	public String getUsername() {
		return username;
	}

	public String getBio() {
		return bio;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public boolean isRemoved() {
		return removedAt != null;
	}
}
