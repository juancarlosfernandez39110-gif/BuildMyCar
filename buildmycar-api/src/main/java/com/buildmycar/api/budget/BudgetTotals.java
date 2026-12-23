package com.buildmycar.api.budget;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.function.Function;

import com.buildmycar.api.modification.Modification;
import com.buildmycar.api.modification.ModificationStatus;
import com.buildmycar.api.money.Money;

/**
 * Cifras de un conjunto de modificaciones, según documentation/budget-rules.md.
 * El margen puede ser negativo; el porcentaje usado es null si no hay nada previsto.
 */
public record BudgetTotals(BigDecimal plannedTotal, BigDecimal spentTotal, BigDecimal margin,
		BigDecimal remainingToBuy, BigDecimal usedPercent) {

	public static BudgetTotals of(Collection<Modification> modifications) {
		BigDecimal planned = sum(modifications, modification ->
				modification.getStatus() == ModificationStatus.DISCARDED ? Money.ZERO : modification.plannedTotal());
		// Lo pagado cuenta en cualquier estado, también si después se descarta.
		BigDecimal spent = sum(modifications, modification ->
				modification.getActualCost() == null ? Money.ZERO : modification.actualTotal());
		BigDecimal remaining = sum(modifications, modification ->
				modification.getStatus() == ModificationStatus.PLANNED ? modification.plannedTotal() : Money.ZERO);
		return new BudgetTotals(planned, spent, planned.subtract(spent), remaining, Money.percent(spent, planned));
	}

	private static BigDecimal sum(Collection<Modification> modifications, Function<Modification, BigDecimal> amount) {
		return modifications.stream().map(amount).reduce(Money.ZERO, BigDecimal::add);
	}
}
