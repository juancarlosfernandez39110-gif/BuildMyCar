package com.buildmycar.api.maintenance;

/** Un aviso junto al coche al que pertenece. */
public record CarReminderResponse(String brand, String model, ReminderResponse reminder) {
}
