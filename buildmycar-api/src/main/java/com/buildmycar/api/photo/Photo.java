package com.buildmycar.api.photo;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.Formula;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.buildmycar.api.project.Project;

/** Datos de una foto. La imagen está en {@link PhotoFile}. */
@Entity
@Table(name = "photos")
public class Photo {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, updatable = false)
	private Long carId;

	/** Null si la foto es del coche en general. */
	@Column(updatable = false)
	private Long projectId;

	@Formula("(SELECT pr.name FROM projects pr WHERE pr.id = project_id)")
	private String projectName;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(nullable = false, length = 20)
	private PhotoStage stage;

	@Column(nullable = false)
	private LocalDate takenOn;

	@Column(nullable = false, updatable = false)
	private int width;

	@Column(nullable = false, updatable = false)
	private int height;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	protected Photo() {
	}

	Photo(Long carId, PhotoRequest data, ProcessedImage image) {
		this.carId = carId;
		this.width = image.width();
		this.height = image.height();
		// MySQL guarda microsegundos: así la respuesta coincide siempre con lo guardado.
		this.createdAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
		update(data);
	}

	Photo(Project project, PhotoRequest data, ProcessedImage image) {
		this(project.getCarId(), data, image);
		this.projectId = project.getId();
		this.projectName = project.getName();
	}

	void update(PhotoRequest data) {
		this.stage = data.stage();
		this.takenOn = data.takenOn();
	}

	public Long getId() {
		return id;
	}

	public Long getCarId() {
		return carId;
	}

	public Long getProjectId() {
		return projectId;
	}

	public String getProjectName() {
		return projectName;
	}

	public PhotoStage getStage() {
		return stage;
	}

	public LocalDate getTakenOn() {
		return takenOn;
	}

	public int getWidth() {
		return width;
	}

	public int getHeight() {
		return height;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
