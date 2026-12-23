package com.buildmycar.api.social;

import com.buildmycar.api.error.NotFoundException;

public class ProfileNotFoundException extends NotFoundException {

	public ProfileNotFoundException() {
		super("No se ha encontrado el perfil");
	}
}
