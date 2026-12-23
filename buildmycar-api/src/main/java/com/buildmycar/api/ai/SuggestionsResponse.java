package com.buildmycar.api.ai;

import java.math.BigDecimal;
import java.util.List;

import com.buildmycar.api.money.Money;
import com.buildmycar.api.part.PartResponse;

/**
 * Consejo de la IA y piezas propuestas, de más a menos prioritaria. Los precios y totales salen del catálogo.
 * {@code overBudget} es lo que el total supera al presupuesto indicado; 0 si no lo supera o no se indicó.
 */
public record SuggestionsResponse(String advice, List<Suggestion> suggestions, BigDecimal total,
		BigDecimal overBudget) {

	public record Suggestion(PartResponse part, int quantity, BigDecimal total, String reason) {
	}

	static SuggestionsResponse of(String advice, List<Suggestion> suggestions, BigDecimal budget) {
		BigDecimal total = suggestions.stream().map(Suggestion::total).reduce(Money.ZERO, BigDecimal::add);
		BigDecimal over = budget == null ? Money.ZERO : total.subtract(Money.exact(budget)).max(Money.ZERO);
		return new SuggestionsResponse(advice, suggestions, total, over);
	}
}
