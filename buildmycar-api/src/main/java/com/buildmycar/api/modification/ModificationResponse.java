package com.buildmycar.api.modification;

import java.math.BigDecimal;
import java.time.Instant;

/** Los costes son por unidad; los totales, de todas las unidades. */
public record ModificationResponse(Long id, Long projectId, String name, ModificationCategory category,
		ModificationStatus status, int quantity, BigDecimal plannedCost, BigDecimal actualCost,
		BigDecimal plannedTotal, BigDecimal actualTotal, Instant createdAt) {

	public static ModificationResponse from(Modification modification) {
		return new ModificationResponse(modification.getId(), modification.getProjectId(), modification.getName(),
				modification.getCategory(), modification.getStatus(), modification.getQuantity(),
				modification.getPlannedCost(), modification.getActualCost(), modification.plannedTotal(),
				modification.actualTotal(), modification.getCreatedAt());
	}
}
