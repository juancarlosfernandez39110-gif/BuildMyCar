package com.buildmycar.app.budget;

import androidx.annotation.Nullable;

import java.math.BigDecimal;

/**
 * Cifras calculadas por la API, en EUR. El margen puede ser negativo, y el porcentaje usado falta si no hay
 * nada previsto. Los nombres son los de la API.
 */
public record BudgetTotals(BigDecimal plannedTotal, BigDecimal spentTotal, BigDecimal margin,
        BigDecimal remainingToBuy, @Nullable BigDecimal usedPercent) {
}
