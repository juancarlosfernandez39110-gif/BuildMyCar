package com.buildmycar.app.maintenance;

/** Un aviso junto al coche al que pertenece. */
public record CarReminder(String brand, String model, Reminder reminder) {
}
