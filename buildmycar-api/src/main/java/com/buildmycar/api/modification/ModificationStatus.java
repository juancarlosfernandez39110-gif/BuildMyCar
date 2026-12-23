package com.buildmycar.api.modification;

public enum ModificationStatus {
	PLANNED,
	PURCHASED,
	INSTALLED,
	DISCARDED;

	/** Una pieza comprada o instalada ya se ha pagado, así que debe tener coste real. */
	public boolean requiresActualCost() {
		return this == PURCHASED || this == INSTALLED;
	}
}
