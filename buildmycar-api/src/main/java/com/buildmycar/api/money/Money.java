package com.buildmycar.api.money;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Escala y redondeo de los importes y porcentajes: el único lugar donde se definen. */
public final class Money {

	public static final int SCALE = 2;
	public static final BigDecimal ZERO = BigDecimal.ZERO.setScale(SCALE);

	private static final int PERCENT_SCALE = 1;
	private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

	private Money() {
	}

	/** Completa los decimales (5 pasa a 5.00). Nunca redondea: un importe con más decimales es un error. */
	public static BigDecimal exact(BigDecimal value) {
		return value.setScale(SCALE, RoundingMode.UNNECESSARY);
	}

	/** Porcentaje con un decimal, o null si el total es cero y no se puede calcular. */
	public static BigDecimal percent(BigDecimal part, BigDecimal total) {
		return total.signum() == 0 ? null
				: part.multiply(HUNDRED).divide(total, PERCENT_SCALE, RoundingMode.HALF_UP);
	}

	/** Coste de cada unidad, o null si no hay unidades y no se puede calcular. */
	public static BigDecimal perUnit(BigDecimal cost, BigDecimal units) {
		return units.signum() == 0 ? null : cost.divide(units, SCALE, RoundingMode.HALF_UP);
	}
}
