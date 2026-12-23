package com.buildmycar.api.part;

import com.buildmycar.api.error.NotFoundException;

public class PartNotFoundException extends NotFoundException {

	public PartNotFoundException() {
		super("No se ha encontrado la pieza");
	}
}
