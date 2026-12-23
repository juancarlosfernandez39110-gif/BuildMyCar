package com.buildmycar.app.maintenance;

import java.math.BigDecimal;
import java.util.List;

/** Mantenimiento de un coche. Los avisos llegan de más a menos urgente, y el historial, del último al primero. */
public record Maintenance(Mileage mileage, List<Reminder> reminders, List<MaintenanceRecord> records,
        Spending spending) {

    public record Spending(BigDecimal maintenance, BigDecimal modifications, BigDecimal total) {
    }
}
