package com.buildmycar.app.project;

import androidx.annotation.Nullable;

/** Proyecto, tal como lo envía y lo recibe la API. */
public final class Project {

    @Nullable
    private Long id;
    private final String name;

    public Project(String name) {
        this.name = name;
    }

    /** Null hasta que se guarda. */
    @Nullable
    public Long id() {
        return id;
    }

    public String name() {
        return name;
    }
}
