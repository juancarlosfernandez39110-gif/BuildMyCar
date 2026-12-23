package com.buildmycar.app.garage;

import androidx.annotation.Nullable;

/** Coche, tal como lo envía y lo recibe la API. */
public final class Car {

    @Nullable
    private Long id;
    private final String brand;
    private final String model;
    private final Integer year;
    private final String engine;
    @Nullable
    private final String licensePlate;
    @Nullable
    private final String notes;
    @Nullable
    private String color;
    @Nullable
    private String body;
    @Nullable
    private Long coverPhotoId;

    public Car(String brand, String model, Integer year, String engine, @Nullable String licensePlate,
            @Nullable String notes) {
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.engine = engine;
        this.licensePlate = licensePlate;
        this.notes = notes;
    }

    /** Null hasta que se guarda. */
    @Nullable
    public Long id() {
        return id;
    }

    public String brand() {
        return brand;
    }

    public String model() {
        return model;
    }

    public Integer year() {
        return year;
    }

    public String engine() {
        return engine;
    }

    @Nullable
    public String licensePlate() {
        return licensePlate;
    }

    @Nullable
    public String notes() {
        return notes;
    }

    /** Color elegido para el coche en 3D, o null si no se ha elegido. */
    @Nullable
    public String color() {
        return color;
    }

    /** Carrocería elegida para el coche en 3D, o null si es la de su modelo. */
    @Nullable
    public String body() {
        return body;
    }

    /** Id de la foto más reciente, o null si no tiene. */
    @Nullable
    public Long coverPhotoId() {
        return coverPhotoId;
    }
}
