package com.buildmycar.api.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
		@NotBlank(message = "El correo es obligatorio")
		@Email(message = "El correo no es válido")
		@Size(max = 254, message = "El correo es demasiado largo")
		String email,

		@NotBlank(message = "La contraseña es obligatoria")
		@Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
		@MaxBytes(value = 72, message = "La contraseña es demasiado larga")
		String password) {

	public RegisterRequest {
		email = Emails.normalize(email);
	}

	/** Evita que la contraseña acabe en un log. */
	@Override
	public String toString() {
		return "RegisterRequest[email=" + email + "]";
	}
}
