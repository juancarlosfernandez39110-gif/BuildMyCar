package com.buildmycar.api.social;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.DynamicUpdate;

/** Un proyecto que su dueño ha compartido. Guarda solo lo que cambia, como {@link Profile}. */
@Entity
@Table(name = "shared_builds")
@DynamicUpdate
public class SharedBuild {

	@Id
	private Long projectId;

	@Column(length = 1000)
	private String description;

	@Column(nullable = false)
	private boolean showCosts;

	@Column(nullable = false, updatable = false)
	private Instant sharedAt;

	/** Cuándo lo retiró la moderación; null si está visible. */
	private Instant removedAt;

	protected SharedBuild() {
	}

	SharedBuild(Long projectId, SharingRequest data) {
		this.projectId = projectId;
		// MySQL guarda microsegundos: así la respuesta coincide siempre con lo guardado.
		this.sharedAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
		update(data);
	}

	void update(SharingRequest data) {
		this.description = data.description();
		this.showCosts = data.showCosts();
	}

	void setRemoved(boolean removed) {
		this.removedAt = removed ? Instant.now().truncatedTo(ChronoUnit.MICROS) : null;
	}

	public Long getProjectId() {
		return projectId;
	}

	public String getDescription() {
		return description;
	}

	public boolean isShowCosts() {
		return showCosts;
	}

	public Instant getSharedAt() {
		return sharedAt;
	}

	public boolean isRemoved() {
		return removedAt != null;
	}
}
