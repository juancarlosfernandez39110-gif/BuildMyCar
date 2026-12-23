package com.buildmycar.app.modification;

import androidx.annotation.Nullable;

import java.math.BigDecimal;

/** Modificación, tal como la envía y la recibe la API. Los costes son por unidad y en EUR. */
public final class Modification {

    @Nullable
    private Long id;
    private final String name;
    private final ModificationCategory category;
    private final ModificationStatus status;
    private final Integer quantity;
    private final BigDecimal plannedCost;
    @Nullable
    private final BigDecimal actualCost;
    @Nullable
    private BigDecimal plannedTotal;
    @Nullable
    private BigDecimal actualTotal;

    public Modification(String name, ModificationCategory category, ModificationStatus status, Integer quantity,
            BigDecimal plannedCost, @Nullable BigDecimal actualCost) {
        this.name = name;
        this.category = category;
        this.status = status;
        this.quantity = quantity;
        this.plannedCost = plannedCost;
        this.actualCost = actualCost;
    }

    /** Null hasta que se guarda. */
    @Nullable
    public Long id() {
        return id;
    }

    public String name() {
        return name;
    }

    public ModificationCategory category() {
        return category;
    }

    public ModificationStatus status() {
        return status;
    }

    public Integer quantity() {
        return quantity;
    }

    public BigDecimal plannedCost() {
        return plannedCost;
    }

    @Nullable
    public BigDecimal actualCost() {
        return actualCost;
    }

    /** Coste previsto de todas las unidades. Lo calcula la API: null hasta que se guarda. */
    @Nullable
    public BigDecimal plannedTotal() {
        return plannedTotal;
    }

    /** Coste real de todas las unidades. Lo calcula la API: null si no se ha pagado nada. */
    @Nullable
    public BigDecimal actualTotal() {
        return actualTotal;
    }
}
