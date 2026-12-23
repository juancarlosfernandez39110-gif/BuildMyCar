package com.buildmycar.app.project;

import androidx.annotation.Nullable;

/** Proyecto, tal como lo envía y lo recibe la API. */
public final class Project {

    @Nullable
    private Long id;
    private final String name;
    @Nullable
    private Long coverPhotoId;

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

    /** Id de la foto más reciente, o null si no tiene. */
    @Nullable
    public Long coverPhotoId() {
        return coverPhotoId;
    }
}
