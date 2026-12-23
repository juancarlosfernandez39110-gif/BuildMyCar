package com.buildmycar.app.power;

import androidx.annotation.Nullable;

import com.buildmycar.app.modification.ModificationStatus;

import java.math.BigDecimal;

/** Una modificación del coche. El coste real es de todas las unidades y falta si no se ha pagado. */
public record PowerPart(long id, String name, String projectName, ModificationStatus status,
        @Nullable BigDecimal actualTotal) {
}
