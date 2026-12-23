package com.buildmycar.api.social;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.buildmycar.api.budget.BudgetTotals;
import com.buildmycar.api.modification.Modification;
import com.buildmycar.api.modification.ModificationCategory;
import com.buildmycar.api.modification.ModificationStatus;
import com.buildmycar.api.photo.Photo;
import com.buildmycar.api.photo.PhotoStage;

/**
 * Un build tal como lo ven los demás. Nunca lleva la matrícula, las notas ni el correo del dueño.
 * Si el dueño no enseña los costes, {@code budget} y todos los importes son null.
 */
public record BuildResponse(Long id, String name, String description, String username, boolean own, String brand,
		String model, int year, String engine, Long coverPhotoId, BudgetTotals budget,
		List<BuildModification> modifications, List<BuildPhoto> photos) {

	public record BuildModification(String name, ModificationCategory category, ModificationStatus status,
			int quantity, BigDecimal plannedCost, BigDecimal actualCost, BigDecimal plannedTotal,
			BigDecimal actualTotal) {

		static BuildModification from(Modification modification, boolean showCosts) {
			return new BuildModification(modification.getName(), modification.getCategory(), modification.getStatus(),
					modification.getQuantity(),
					showCosts ? modification.getPlannedCost() : null,
					showCosts ? modification.getActualCost() : null,
					showCosts ? modification.plannedTotal() : null,
					showCosts ? modification.actualTotal() : null);
		}
	}

	public record BuildPhoto(Long id, PhotoStage stage, LocalDate takenOn, int width, int height) {

		static BuildPhoto from(Photo photo) {
			return new BuildPhoto(photo.getId(), photo.getStage(), photo.getTakenOn(), photo.getWidth(),
					photo.getHeight());
		}
	}
}
