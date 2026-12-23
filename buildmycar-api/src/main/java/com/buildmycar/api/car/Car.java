package com.buildmycar.api.car;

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
@Table(name = "cars")
public class Car {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, updatable = false)
	private Long userId;

	@Column(nullable = false, length = 50)
	private String brand;

	@Column(nullable = false, length = 100)
	private String model;

	@Column(nullable = false)
	private int year;

	@Column(nullable = false, length = 100)
	private String engine;

	@Column(length = 15)
	private String licensePlate;

	@Column(length = 2000)
	private String notes;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	/** La foto más reciente del coche; null si no tiene. */
	@Formula("(SELECT ph.id FROM photos ph WHERE ph.car_id = id ORDER BY ph.taken_on DESC, ph.id DESC LIMIT 1)")
	private Long coverPhotoId;

	protected Car() {
	}

	public Car(Long userId, CarRequest data) {
		this.userId = userId;
		// MySQL guarda microsegundos: así la respuesta coincide siempre con lo guardado.
		this.createdAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
		update(data);
	}

	public void update(CarRequest data) {
		this.brand = data.brand();
		this.model = data.model();
		this.year = data.year();
		this.engine = data.engine();
		this.licensePlate = data.licensePlate();
		this.notes = data.notes();
	}

	public Long getId() {
		return id;
	}

	public Long getUserId() {
		return userId;
	}

	public String getBrand() {
		return brand;
	}

	public String getModel() {
		return model;
	}

	public int getYear() {
		return year;
	}

	public String getEngine() {
		return engine;
	}

	public String getLicensePlate() {
		return licensePlate;
	}

	public String getNotes() {
		return notes;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Long getCoverPhotoId() {
		return coverPhotoId;
	}
}
