package com.buildmycar.api.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos de un proyecto, tanto al crearlo como al editarlo. */
public record ProjectRequest(
		@NotBlank(message = "El nombre es obligatorio")
		@Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
		String name) {

	public ProjectRequest {
		name = name == null ? null : name.strip();
	}
}
