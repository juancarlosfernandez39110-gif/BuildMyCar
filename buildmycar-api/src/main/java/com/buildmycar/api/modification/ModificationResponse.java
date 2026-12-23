package com.buildmycar.api.modification;

import java.math.BigDecimal;
import java.time.Instant;

public record ModificationResponse(Long id, Long projectId, String name, ModificationCategory category,
		ModificationStatus status, int quantity, BigDecimal plannedCost, BigDecimal actualCost, Instant createdAt) {

	public static ModificationResponse from(Modification modification) {
		return new ModificationResponse(modification.getId(), modification.getProjectId(), modification.getName(),
				modification.getCategory(), modification.getStatus(), modification.getQuantity(),
				modification.getPlannedCost(), modification.getActualCost(), modification.getCreatedAt());
	}
}
