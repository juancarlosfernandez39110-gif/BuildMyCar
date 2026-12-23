package com.buildmycar.api.project;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.Formula;

@Entity
@Table(name = "projects")
public class Project {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, updatable = false)
	private Long carId;

	@Column(nullable = false, length = 100)
	private String name;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	/** La foto más reciente del proyecto; null si no tiene. */
	@Formula("(SELECT ph.id FROM photos ph WHERE ph.project_id = id ORDER BY ph.taken_on DESC, ph.id DESC LIMIT 1)")
	private Long coverPhotoId;

	protected Project() {
	}

	public Project(Long carId, ProjectRequest data) {
		this.carId = carId;
		// MySQL guarda microsegundos: así la respuesta coincide siempre con lo guardado.
		this.createdAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
		update(data);
	}

	public void update(ProjectRequest data) {
		this.name = data.name();
	}

	public Long getId() {
		return id;
	}

	public Long getCarId() {
		return carId;
	}

	public String getName() {
		return name;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Long getCoverPhotoId() {
		return coverPhotoId;
	}
}
