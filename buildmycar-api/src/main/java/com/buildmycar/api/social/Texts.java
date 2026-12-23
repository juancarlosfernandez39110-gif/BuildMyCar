package com.buildmycar.api.social;

final class Texts {

	private Texts() {
	}

	/** Un texto opcional en blanco equivale a no enviarlo. */
	static String stripToNull(String text) {
		return text == null || text.isBlank() ? null : text.strip();
	}
}
