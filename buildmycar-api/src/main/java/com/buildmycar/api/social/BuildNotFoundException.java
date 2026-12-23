package com.buildmycar.api.social;

import com.buildmycar.api.error.NotFoundException;

public class BuildNotFoundException extends NotFoundException {

	public BuildNotFoundException() {
		super("Este build no existe o ya no se comparte");
	}
}
