package com.buildmycar.app.car3d;

import androidx.annotation.Nullable;

/** Aspecto del coche en 3D. Sin elegir, el color es el inicial y la carrocería, la de su modelo. */
public record CarLook(@Nullable String color, @Nullable String body) {
}
