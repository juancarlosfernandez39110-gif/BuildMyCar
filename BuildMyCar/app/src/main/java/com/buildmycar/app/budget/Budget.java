package com.buildmycar.app.budget;

import com.buildmycar.app.modification.ModificationCategory;

import java.util.List;

/** Presupuesto de un proyecto o de un coche, tal como lo envía la API. */
public record Budget(BudgetTotals total, List<CategoryBudget> categories) {

    public record CategoryBudget(ModificationCategory category, BudgetTotals total) {
    }

    /** Sin modificaciones no hay cifras que mostrar. */
    public boolean isEmpty() {
        return categories.isEmpty();
    }
}
