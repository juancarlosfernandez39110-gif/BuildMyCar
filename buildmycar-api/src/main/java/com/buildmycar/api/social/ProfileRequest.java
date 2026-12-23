package com.buildmycar.api.social;

import java.util.Locale;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos del perfil público, tanto al crearlo como al editarlo. */
public record ProfileRequest(
		@NotBlank(message = "El nombre de usuario es obligatorio")
		// El texto vacío ya lo explica el mensaje anterior.
		@Pattern(regexp = "|[a-z0-9_]{3,20}",
				message = "Usa entre 3 y 20 letras sin tildes, números o guiones bajos")
		String username,

		@Size(max = 300, message = "La presentación no puede superar los 300 caracteres")
		String bio) {

	public ProfileRequest {
		username = username == null ? null : username.strip().toLowerCase(Locale.ROOT);
		bio = Texts.stripToNull(bio);
	}
}
