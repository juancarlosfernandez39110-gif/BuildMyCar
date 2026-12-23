package com.buildmycar.api.power;

import com.buildmycar.api.error.NotFoundException;

public class PowerGainNotFoundException extends NotFoundException {

	public PowerGainNotFoundException() {
		super("No se ha encontrado la mejora de potencia");
	}
}
