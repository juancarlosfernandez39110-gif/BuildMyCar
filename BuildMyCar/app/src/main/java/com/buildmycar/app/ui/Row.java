package com.buildmycar.app.ui;

import androidx.annotation.Nullable;

/** Textos de una fila de lista. */
public record Row(long id, String title, @Nullable String subtitle, @Nullable String detail) {
}
