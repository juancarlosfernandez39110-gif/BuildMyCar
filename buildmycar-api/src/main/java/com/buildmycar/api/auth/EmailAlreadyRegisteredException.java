package com.buildmycar.api.auth;

public class EmailAlreadyRegisteredException extends RuntimeException {

	public EmailAlreadyRegisteredException() {
		super("Ya existe una cuenta con ese correo");
	}
}
