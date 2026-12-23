package com.buildmycar.api.power;

import java.math.BigDecimal;

import com.buildmycar.api.modification.Modification;
import com.buildmycar.api.modification.ModificationCategory;
import com.buildmycar.api.modification.ModificationStatus;

/** Una modificación del coche. El coste real es de todas las unidades; null si no se ha pagado. */
public record PowerPart(Long id, String name, String projectName, ModificationCategory category,
		ModificationStatus status, BigDecimal actualTotal) {

	static PowerPart of(Modification modification, String projectName) {
		return new PowerPart(modification.getId(), modification.getName(), projectName, modification.getCategory(),
				modification.getStatus(), modification.actualTotal());
	}
}
