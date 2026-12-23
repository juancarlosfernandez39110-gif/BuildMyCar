package com.buildmycar.api.maintenance;

/** Topes de los datos y textos compartidos por las peticiones de mantenimiento. */
final class Limits {

	static final int KM = 9_999_999;
	static final String KM_MESSAGE = "Los kilómetros no pueden superar 9.999.999";
	static final int NAME = 100;
	static final String NAME_MESSAGE = "El nombre no puede superar los 100 caracteres";
	static final String TYPE_REQUIRED = "El tipo es obligatorio";

	private Limits() {
	}

	/** El nombre solo se guarda en OTHER; en los demás tipos sobra. */
	static String nameFor(MaintenanceType type, String name) {
		return type != MaintenanceType.OTHER || name == null || name.isBlank() ? null : name.strip();
	}
}
