package com.buildmycar.app.ai;

import androidx.annotation.Nullable;

import java.math.BigDecimal;

/** Lo que el usuario quiere conseguir y, si lo indica, cuánto puede gastar. */
public final class SuggestionsQuery {

    private final String goal;
    @Nullable
    private final BigDecimal budget;

    public SuggestionsQuery(String goal, @Nullable BigDecimal budget) {
        this.goal = goal;
        this.budget = budget;
    }
}
