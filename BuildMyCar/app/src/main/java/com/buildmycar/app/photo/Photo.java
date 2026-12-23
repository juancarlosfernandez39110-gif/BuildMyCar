package com.buildmycar.app.photo;

import androidx.annotation.Nullable;

import java.time.LocalDate;

/** Datos de una foto, tal como los envía y los recibe la API. La imagen la carga {@link PhotoLoader}. */
public final class Photo {

    @Nullable
    private Long id;
    @Nullable
    private Long projectId;
    @Nullable
    private String projectName;
    private final PhotoStage stage;
    private final String takenOn;
    private int width;
    private int height;

    public Photo(PhotoStage stage, LocalDate takenOn) {
        this.stage = stage;
        this.takenOn = takenOn.toString();
    }

    /** Null hasta que se guarda. */
    @Nullable
    public Long id() {
        return id;
    }

    /** Null si la foto es del coche en general. */
    @Nullable
    public Long projectId() {
        return projectId;
    }

    /** Null si la foto es del coche en general. */
    @Nullable
    public String projectName() {
        return projectName;
    }

    public PhotoStage stage() {
        return stage;
    }

    public LocalDate takenOn() {
        return LocalDate.parse(takenOn);
    }

    /** Ancho entre alto. */
    public float ratio() {
        return (float) width / height;
    }
}
