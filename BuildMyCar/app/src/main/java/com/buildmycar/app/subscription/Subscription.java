package com.buildmycar.app.subscription;

import androidx.annotation.Nullable;

import com.buildmycar.app.ui.Dates;

import java.time.Instant;
import java.time.ZoneId;

/** Suscripción que da acceso a la IA. */
public final class Subscription {

    private Plan plan;
    private int monthlyLimit;
    private int remaining;
    private String until;
    private boolean renews;
    @Nullable
    private Plan nextPlan;

    public Plan plan() {
        return plan;
    }

    public int monthlyLimit() {
        return monthlyLimit;
    }

    public int remaining() {
        return remaining;
    }

    /** Día en que se renueva o, si no se renueva, en que termina. */
    public String until() {
        return Dates.format(Instant.parse(until).atZone(ZoneId.systemDefault()).toLocalDate());
    }

    public boolean renews() {
        return renews;
    }

    /** Plan al que cambia al renovarse; null si sigue en el mismo. */
    @Nullable
    public Plan nextPlan() {
        return nextPlan;
    }
}
