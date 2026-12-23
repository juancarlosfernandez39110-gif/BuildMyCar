package com.buildmycar.api.power;

import java.math.BigDecimal;
import java.util.Collection;

import com.buildmycar.api.modification.Modification;
import com.buildmycar.api.money.Money;

/**
 * Lo que ha costado ganar potencia, según documentation/power-rules.md.
 *
 * @param gain CV ganados; null si falta la potencia de después
 * @param cost coste real de las piezas; null si alguna no lo tiene, porque la suma engañaría
 * @param costPerHp euros por cada CV; null si no hay ganancia o coste con que calcularlo
 * @param hpPer100Euros CV por cada 100 €; null en los mismos casos
 */
public record PowerPerEuro(BigDecimal powerBefore, BigDecimal powerAfter, BigDecimal gain, BigDecimal cost,
		BigDecimal costPerHp, BigDecimal hpPer100Euros) {

	static PowerPerEuro of(BigDecimal before, BigDecimal after, Collection<Modification> parts) {
		BigDecimal gain = after == null ? null : after.subtract(before);
		BigDecimal cost = parts.stream().anyMatch(part -> part.getActualCost() == null) ? null
				: parts.stream().map(Modification::actualTotal).reduce(Money.ZERO, BigDecimal::add);
		if (gain == null || gain.signum() <= 0 || cost == null || cost.signum() == 0) {
			return new PowerPerEuro(before, after, gain, cost, null, null);
		}
		// El «porcentaje» de los CV sobre los euros son justo los CV de cada 100 €.
		return new PowerPerEuro(before, after, gain, cost, Money.perUnit(cost, gain), Money.percent(gain, cost));
	}
}
