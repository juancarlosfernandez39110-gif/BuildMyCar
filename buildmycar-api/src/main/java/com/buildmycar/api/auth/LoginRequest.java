package com.buildmycar.api.auth;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
		@NotBlank(message = "El correo es obligatorio")
		String email,

		@NotBlank(message = "La contraseña es obligatoria")
		String password) {

	public LoginRequest {
		email = Emails.normalize(email);
	}

	/** Evita que la contraseña acabe en un log. */
	@Override
	public String toString() {
		return "LoginRequest[email=" + email + "]";
	}
}
