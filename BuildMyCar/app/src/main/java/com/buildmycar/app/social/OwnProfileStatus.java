package com.buildmycar.app.social;

import androidx.annotation.Nullable;

/** El perfil es null si el usuario no lo ha creado. */
public record OwnProfileStatus(@Nullable OwnProfile profile, boolean moderator) {
}
