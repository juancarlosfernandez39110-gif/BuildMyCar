package com.buildmycar.api.error;

/** El dato no existe o es de otro usuario: no se distingue, para no revelar datos ajenos. */
public abstract class NotFoundException extends RuntimeException {

	protected NotFoundException(String message) {
		super(message);
	}
}
