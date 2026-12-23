package com.buildmycar.api.maintenance;

import com.buildmycar.api.error.NotFoundException;

public class MaintenanceNotFoundException extends NotFoundException {

	public MaintenanceNotFoundException(String message) {
		super(message);
	}
}
