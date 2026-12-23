package com.buildmycar.api.social;

import org.springframework.http.HttpStatus;

/** Una acción que las reglas de la parte social no permiten. El mensaje se puede enseñar al usuario. */
public class SocialRuleException extends RuntimeException {

	private final HttpStatus status;

	private SocialRuleException(HttpStatus status, String message) {
		super(message);
		this.status = status;
	}

	static SocialRuleException usernameTaken() {
		return new SocialRuleException(HttpStatus.CONFLICT, "Ese nombre de usuario ya está en uso");
	}

	static SocialRuleException profileNeeded() {
		return new SocialRuleException(HttpStatus.CONFLICT, "Crea tu perfil público antes de compartir un proyecto");
	}

	static SocialRuleException notShared() {
		return new SocialRuleException(HttpStatus.CONFLICT, "Comparte el proyecto antes de crear su QR");
	}

	static SocialRuleException ownContent() {
		return new SocialRuleException(HttpStatus.CONFLICT, "No puedes denunciar tu propio contenido");
	}

	static SocialRuleException profileRemoved() {
		return new SocialRuleException(HttpStatus.FORBIDDEN, "Tu perfil se ha retirado por incumplir las normas");
	}

	static SocialRuleException buildRemoved() {
		return new SocialRuleException(HttpStatus.FORBIDDEN, "Este proyecto se ha retirado por incumplir las normas");
	}

	static SocialRuleException moderatorsOnly() {
		return new SocialRuleException(HttpStatus.FORBIDDEN, "Solo puede hacerlo un moderador");
	}

	public HttpStatus getStatus() {
		return status;
	}
}
