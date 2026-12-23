package com.buildmycar.app.power;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.buildmycar.app.R;

import java.math.BigDecimal;

/**
 * Cifras calculadas por la API, en CV y EUR. El coste falta si alguna pieza no tiene coste real, y las dos últimas si
 * no se pueden calcular. Los nombres son los de la API.
 */
public record PowerPerEuro(BigDecimal powerBefore, @Nullable BigDecimal powerAfter, @Nullable BigDecimal gain,
        @Nullable BigDecimal cost, @Nullable BigDecimal costPerHp, @Nullable BigDecimal hpPer100Euros) {

    /** Texto que explica por qué no hay CV por euro. */
    @StringRes
    int missingReason(boolean hasParts) {
        if (gain == null) {
            return R.string.power_missing_after;
        }
        if (gain.signum() <= 0) {
            return R.string.power_no_gain;
        }
        if (!hasParts) {
            return R.string.power_missing_parts;
        }
        return cost == null ? R.string.power_missing_cost : R.string.power_free;
    }
}
