package com.buildmycar.api.maintenance;

import java.time.LocalDate;

/** noticeFrom es el primer día en que se avisa por la fecha, para que la app avise también sin conexión. */
public record ReminderResponse(Long id, Long carId, MaintenanceType type, String name, LocalDate dueOn, Integer dueKm,
		Integer everyMonths, Integer everyKm, ReminderStatus status, LocalDate noticeFrom, Integer kmLeft) {

	static ReminderResponse from(MaintenanceReminder reminder, LocalDate today, Integer currentKm) {
		return new ReminderResponse(reminder.getId(), reminder.getCarId(), reminder.getType(), reminder.getName(),
				reminder.getDueOn(), reminder.getDueKm(), reminder.getEveryMonths(), reminder.getEveryKm(),
				reminder.statusOn(today, currentKm), reminder.noticeFrom(), reminder.kmLeft(currentKm));
	}
}
