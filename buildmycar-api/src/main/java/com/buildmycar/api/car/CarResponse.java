package com.buildmycar.api.car;

import java.time.Instant;

public record CarResponse(Long id, String brand, String model, int year, String engine, String licensePlate,
		String notes, Long coverPhotoId, Instant createdAt) {

	public static CarResponse from(Car car) {
		return new CarResponse(car.getId(), car.getBrand(), car.getModel(), car.getYear(), car.getEngine(),
				car.getLicensePlate(), car.getNotes(), car.getCoverPhotoId(), car.getCreatedAt());
	}
}
