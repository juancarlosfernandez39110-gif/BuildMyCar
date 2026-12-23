package com.buildmycar.api.maintenance;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RecordResponse(Long id, Long carId, MaintenanceType type, String name, LocalDate doneOn, Integer km,
		BigDecimal cost) {

	static RecordResponse from(MaintenanceRecord record) {
		return new RecordResponse(record.getId(), record.getCarId(), record.getType(), record.getName(),
				record.getDoneOn(), record.getKm(), record.getCost());
	}
}
