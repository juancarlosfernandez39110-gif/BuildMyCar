package com.buildmycar.app.maintenance;

import androidx.annotation.Nullable;

/** Últimos kilómetros indicados; null si todavía no hay. */
public record Mileage(@Nullable Integer km, @Nullable String updatedOn) {
}
