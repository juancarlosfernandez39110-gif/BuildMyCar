package com.buildmycar.api.photo;

/** El archivo subido no es una imagen que se pueda guardar. El mensaje se muestra al usuario. */
public class InvalidImageException extends RuntimeException {

	public InvalidImageException(String message) {
		super(message);
	}
}
