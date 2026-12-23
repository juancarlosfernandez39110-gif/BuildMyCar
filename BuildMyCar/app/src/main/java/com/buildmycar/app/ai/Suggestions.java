package com.buildmycar.app.ai;

import com.buildmycar.app.part.Part;

import java.math.BigDecimal;
import java.util.List;

/** Consejo de la IA y piezas propuestas. Los importes los calcula la API. */
public final class Suggestions {

    private String advice;
    private List<Suggestion> suggestions;
    private BigDecimal total;
    private BigDecimal overBudget;

    public String advice() {
        return advice;
    }

    public List<Suggestion> suggestions() {
        return suggestions;
    }

    public BigDecimal total() {
        return total;
    }

    /** Lo que el total supera al presupuesto indicado; 0 si no lo supera. */
    public BigDecimal overBudget() {
        return overBudget;
    }

    public static final class Suggestion {

        private Part part;
        private int quantity;
        private BigDecimal total;
        private String reason;

        public Part part() {
            return part;
        }

        public int quantity() {
            return quantity;
        }

        public BigDecimal total() {
            return total;
        }

        public String reason() {
            return reason;
        }
    }
}
