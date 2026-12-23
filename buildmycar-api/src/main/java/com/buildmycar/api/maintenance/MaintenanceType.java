package com.buildmycar.api.maintenance;

/** Tipos de mantenimiento. Solo OTHER lleva un nombre escrito por el usuario. */
public enum MaintenanceType {
	OIL,
	SERVICE,
	ITV,
	INSURANCE,
	ROAD_TAX,
	TYRES,
	BRAKES,
	TIMING_BELT,
	BATTERY,
	REPAIR,
	OTHER;

	/** La ITV, el seguro y el impuesto vencen en una fecha fija: pasarlos unos días antes no la adelanta. */
	boolean keepsItsDate() {
		return this == ITV || this == INSURANCE || this == ROAD_TAX;
	}
}
