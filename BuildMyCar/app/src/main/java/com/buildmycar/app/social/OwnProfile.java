package com.buildmycar.app.social;

import androidx.annotation.Nullable;

/** Perfil público del usuario, tal como lo envía y lo recibe la API. */
public record OwnProfile(@Nullable String username, @Nullable String bio, boolean removed) {

    /** Datos para guardar: si se ha retirado solo lo decide el servidor. */
    public OwnProfile(@Nullable String username, @Nullable String bio) {
        this(username, bio, false);
    }
}
