package com.buildmycar.api.auth;

import java.util.Locale;

final class Emails {

	private Emails() {
	}

	/** Un mismo correo se guarda y se busca siempre igual, se escriba como se escriba. */
	static String normalize(String email) {
		return email == null ? null : email.strip().toLowerCase(Locale.ROOT);
	}
}
