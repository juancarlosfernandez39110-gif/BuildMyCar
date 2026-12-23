package com.buildmycar.app.social;

import androidx.annotation.Nullable;

/** Denuncia que se envía a la API. */
public record Report(ReportReason reason, @Nullable String details) {
}
