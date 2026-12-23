package com.buildmycar.api.budget;

import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.buildmycar.api.modification.Modification;
import com.buildmycar.api.modification.ModificationCategory;

/** Presupuesto de un proyecto o de un coche: el total y el detalle de las categorías que tienen modificaciones. */
public record BudgetResponse(BudgetTotals total, List<CategoryBudget> categories) {

	public record CategoryBudget(ModificationCategory category, BudgetTotals total) {
	}

	static BudgetResponse of(Collection<Modification> modifications) {
		Map<ModificationCategory, List<Modification>> byCategory = modifications.stream().collect(Collectors.groupingBy(
				Modification::getCategory, () -> new EnumMap<>(ModificationCategory.class), Collectors.toList()));
		return new BudgetResponse(BudgetTotals.of(modifications), byCategory.entrySet().stream()
				.map(entry -> new CategoryBudget(entry.getKey(), BudgetTotals.of(entry.getValue())))
				.toList());
	}
}
