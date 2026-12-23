package com.buildmycar.app.social;

import androidx.annotation.Nullable;

import java.util.List;

/** Perfil público tal como lo ven los demás. */
public record Profile(String username, @Nullable String bio, boolean own, List<BuildSummary> builds) {
}
