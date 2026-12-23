package com.buildmycar.api.photo;

import com.buildmycar.api.error.NotFoundException;

public class PhotoNotFoundException extends NotFoundException {

	public PhotoNotFoundException() {
		super("No se ha encontrado la foto");
	}
}
