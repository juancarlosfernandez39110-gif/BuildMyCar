package com.buildmycar.app.social;

import androidx.annotation.Nullable;

/** Si un proyecto está compartido y cómo, tal como lo envía y lo recibe la API. */
public record Sharing(boolean shared, @Nullable String description, boolean showCosts, boolean removed) {

    /** Datos para compartir el proyecto. */
    public Sharing(@Nullable String description, boolean showCosts) {
        this(true, description, showCosts, false);
    }
}
