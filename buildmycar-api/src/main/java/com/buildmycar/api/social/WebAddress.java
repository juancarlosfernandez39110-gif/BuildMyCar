package com.buildmycar.api.social;

import java.net.URI;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Dirección de la web, según WEB_URL. */
@Component
class WebAddress {

	/** Este ordenador o la red de casa: nadie más puede abrir esas direcciones. */
	private static final Pattern LOCAL = Pattern.compile("""
			localhost|[^.]+|.+\\.local|\\[.*]|127\\..+|10(\\.\\d+){3}|192\\.168\\..+|169\\.254\\..+|172\\.(1[6-9]|2\\d|3[01])\\..+""");

	private final String url;
	private final boolean local;

	WebAddress(@Value("${app.web-url}") String url) {
		this.url = url.strip().replaceFirst("/+$", "");
		if (!this.url.matches("https?://[^/?#\\s]+")) {
			throw invalid();
		}
		String host;
		try {
			host = URI.create(this.url).getHost();
		}
		catch (IllegalArgumentException ex) {
			throw invalid();
		}
		if (host == null) {
			throw invalid();
		}
		this.local = LOCAL.matcher(host.toLowerCase()).matches();
	}

	String ofQr(String code) {
		return url + "/qr/" + code;
	}

	boolean isLocal() {
		return local;
	}

	private static IllegalStateException invalid() {
		return new IllegalStateException("WEB_URL debe ser solo la dirección de la web, como https://www.ejemplo.com");
	}
}
