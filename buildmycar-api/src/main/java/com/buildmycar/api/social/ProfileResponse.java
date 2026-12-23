package com.buildmycar.api.social;

import java.util.List;

/** Perfil tal como lo ven los demás. {@code own} indica si es el del usuario que pregunta. */
public record ProfileResponse(String username, String bio, boolean own, List<BuildSummary> builds) {
}
