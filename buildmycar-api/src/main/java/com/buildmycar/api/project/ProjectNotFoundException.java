package com.buildmycar.api.project;

import com.buildmycar.api.error.NotFoundException;

public class ProjectNotFoundException extends NotFoundException {

	public ProjectNotFoundException() {
		super("No se ha encontrado el proyecto");
	}
}
