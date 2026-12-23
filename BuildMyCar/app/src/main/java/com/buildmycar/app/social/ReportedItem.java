package com.buildmycar.app.social;

import androidx.annotation.Nullable;

import java.util.List;

/** Un build o un perfil con denuncias. En un perfil, buildId y buildName son null. */
public record ReportedItem(@Nullable Long buildId, @Nullable String buildName, String username, @Nullable String text,
        boolean removed, List<Report> reports) {
}
