package com.buildmycar.api.maintenance;

import java.math.BigDecimal;
import java.util.List;

/** Mantenimiento de un coche: kilómetros, avisos de más a menos urgente, historial y gasto. */
public record MaintenanceResponse(MileageResponse mileage, List<ReminderResponse> reminders,
		List<RecordResponse> records, Spending spending) {

	/** El mantenimiento va aparte de las modificaciones, para no alterar el margen de los proyectos. */
	public record Spending(BigDecimal maintenance, BigDecimal modifications, BigDecimal total) {
	}
}
