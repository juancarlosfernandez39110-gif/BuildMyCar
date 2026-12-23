package com.buildmycar.app.ui;

import androidx.annotation.Nullable;

/** Textos de una fila de lista y, en algunas, su foto. */
public record Row(long id, String title, @Nullable String subtitle, @Nullable String detail, @Nullable Cover cover) {

    /** Foto de la fila, a todo el ancho o en pequeño. Sin photoId muestra un dibujo en su lugar. */
    public record Cover(@Nullable Long photoId, boolean large, @Nullable Long buildId) {

        /** Foto propia, no de un build compartido. */
        public Cover(@Nullable Long photoId, boolean large) {
            this(photoId, large, null);
        }
    }

    /** Fila sin sitio para una foto. */
    public Row(long id, String title, @Nullable String subtitle, @Nullable String detail) {
        this(id, title, subtitle, detail, null);
    }
}
