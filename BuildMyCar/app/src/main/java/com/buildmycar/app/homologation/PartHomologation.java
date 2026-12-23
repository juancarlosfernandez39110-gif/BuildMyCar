package com.buildmycar.app.homologation;

import androidx.annotation.Nullable;

/** topic es null si la guía no reconoce la pieza. */
public record PartHomologation(@Nullable Topic topic) {
}
