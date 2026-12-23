package com.buildmycar.app.modification;

import android.content.Context;

import androidx.annotation.Nullable;

import com.buildmycar.app.R;
import com.buildmycar.app.ui.Numbers;

import java.math.BigDecimal;

/** Costes de una modificación, escritos para una lista. */
public final class CostText {

    private CostText() {
    }

    /** El coste real va en otra línea y solo si lo hay. */
    public static String of(Context context, int quantity, BigDecimal plannedCost, BigDecimal plannedTotal,
            @Nullable BigDecimal actualCost, @Nullable BigDecimal actualTotal) {
        String planned = context.getString(R.string.modification_planned,
                units(context, quantity, plannedCost, plannedTotal));
        return actualCost == null ? planned : planned + "\n" + context.getString(R.string.modification_actual,
                units(context, quantity, actualCost, actualTotal));
    }

    /** Con varias unidades muestra también el total, que es lo que suma en el presupuesto. */
    private static String units(Context context, int quantity, BigDecimal unitCost, BigDecimal total) {
        return quantity == 1 ? Numbers.formatCost(unitCost)
                : context.getString(R.string.modification_units, quantity, Numbers.formatCost(unitCost),
                        Numbers.formatCost(total));
    }
}
