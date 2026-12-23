package com.buildmycar.api.maintenance;

import java.time.LocalDate;

/** Los dos datos son null si el usuario todavía no ha indicado los kilómetros. */
public record MileageResponse(Integer km, LocalDate updatedOn) {

	static MileageResponse from(CarMileage mileage) {
		return mileage == null ? new MileageResponse(null, null)
				: new MileageResponse(mileage.getKm(), mileage.getUpdatedOn());
	}
}
