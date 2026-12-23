package com.buildmycar.app.maintenance;

import androidx.annotation.Nullable;

import java.time.LocalDate;

/** Aviso de mantenimiento, tal como lo envía y lo recibe la API. El nombre solo existe en el tipo OTHER. */
public record Reminder(@Nullable Long id, @Nullable Long carId, MaintenanceType type, @Nullable String name,
        @Nullable String dueOn, @Nullable Integer dueKm, @Nullable Integer everyMonths, @Nullable Integer everyKm,
        @Nullable ReminderStatus status, @Nullable String noticeFrom, @Nullable Integer kmLeft) {

    /** Los datos que rellena el usuario. */
    public Reminder(MaintenanceType type, @Nullable String name, @Nullable LocalDate dueOn, @Nullable Integer dueKm,
            @Nullable Integer everyMonths, @Nullable Integer everyKm) {
        this(null, null, type, name, dueOn == null ? null : dueOn.toString(), dueKm, everyMonths, everyKm, null, null,
                null);
    }

    @Nullable
    public LocalDate dueDay() {
        return dueOn == null ? null : LocalDate.parse(dueOn);
    }

    /** Pone al día el estado que calculó el servidor, para poder avisar sin conexión cuando pasan los días. */
    public ReminderStatus statusOn(LocalDate today) {
        if (dueOn != null && today.isAfter(dueDay())) {
            return ReminderStatus.OVERDUE;
        }
        boolean noticed = noticeFrom != null && !today.isBefore(LocalDate.parse(noticeFrom));
        return status == ReminderStatus.OK && noticed ? ReminderStatus.SOON : status;
    }
}
