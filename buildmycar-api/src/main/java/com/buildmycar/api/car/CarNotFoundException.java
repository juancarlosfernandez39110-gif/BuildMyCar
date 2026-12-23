package com.buildmycar.api.car;

import com.buildmycar.api.error.NotFoundException;

public class CarNotFoundException extends NotFoundException {

	public CarNotFoundException() {
		super("No se ha encontrado el coche");
	}
}
