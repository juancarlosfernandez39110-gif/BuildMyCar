package com.buildmycar.api.modification;

import com.buildmycar.api.error.NotFoundException;

public class ModificationNotFoundException extends NotFoundException {

	public ModificationNotFoundException() {
		super("No se ha encontrado la modificación");
	}
}
