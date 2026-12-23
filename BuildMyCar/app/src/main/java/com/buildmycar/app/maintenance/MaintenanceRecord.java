package com.buildmycar.app.maintenance;

import androidx.annotation.Nullable;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Un mantenimiento hecho, tal como lo envía y lo recibe la API. */
public record MaintenanceRecord(@Nullable Long id, @Nullable MaintenanceType type, @Nullable String name,
        String doneOn, @Nullable Integer km, BigDecimal cost) {

    /** Los datos que rellena el usuario. Al marcar un aviso como hecho, el tipo y el nombre los pone la API. */
    public MaintenanceRecord(@Nullable MaintenanceType type, @Nullable String name, LocalDate doneOn,
            @Nullable Integer km, BigDecimal cost) {
        this(null, type, name, doneOn.toString(), km, cost);
    }

    public LocalDate doneDay() {
        return LocalDate.parse(doneOn);
    }
}
