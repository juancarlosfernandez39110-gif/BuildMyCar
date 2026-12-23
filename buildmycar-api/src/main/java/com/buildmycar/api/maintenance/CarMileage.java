package com.buildmycar.api.maintenance;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Últimos kilómetros conocidos de un coche. */
@Entity
@Table(name = "car_mileages")
public class CarMileage {

	@Id
	private Long carId;

	@Column(nullable = false)
	private int km;

	@Column(nullable = false)
	private LocalDate updatedOn;

	protected CarMileage() {
	}

	CarMileage(Long carId, int km, LocalDate updatedOn) {
		this.carId = carId;
		this.km = km;
		this.updatedOn = updatedOn;
	}

	public Long getCarId() {
		return carId;
	}

	public int getKm() {
		return km;
	}

	public LocalDate getUpdatedOn() {
		return updatedOn;
	}
}
