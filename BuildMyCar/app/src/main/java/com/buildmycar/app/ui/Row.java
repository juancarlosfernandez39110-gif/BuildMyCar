package com.buildmycar.app.ui;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;

/** Textos de una fila de lista y, en algunas, su foto o su dibujo. Sin dibujo, icon es 0. */
public record Row(long id, String title, @Nullable String subtitle, @Nullable String detail, @Nullable Cover cover,
        @DrawableRes int icon) {

    /** Foto de la fila, a todo el ancho o en pequeño. Sin photoId muestra un dibujo en su lugar. */
    public record Cover(@Nullable Long photoId, boolean large, @Nullable Long buildId) {

        /** Foto propia, no de un build compartido. */
        public Cover(@Nullable Long photoId, boolean large) {
            this(photoId, large, null);
        }
    }

    /** Fila sin sitio para una foto. */
    public Row(long id, String title, @Nullable String subtitle, @Nullable String detail) {
        this(id, title, subtitle, detail, null, 0);
    }

    public Row(long id, String title, @Nullable String subtitle, @Nullable String detail, @Nullable Cover cover) {
        this(id, title, subtitle, detail, cover, 0);
    }

    /** Fila con el dibujo de su categoría. */
    public Row(long id, String title, @Nullable String subtitle, @Nullable String detail, @DrawableRes int icon) {
        this(id, title, subtitle, detail, null, icon);
    }
}
