package com.buildmycar.api.social;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReportRequest(
		@NotNull(message = "El motivo es obligatorio")
		ReportReason reason,

		@Size(max = 500, message = "La explicación no puede superar los 500 caracteres")
		String details) {

	public ReportRequest {
		details = Texts.stripToNull(details);
	}
}
