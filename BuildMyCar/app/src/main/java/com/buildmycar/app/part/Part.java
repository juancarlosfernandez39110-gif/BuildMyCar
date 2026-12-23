package com.buildmycar.app.part;

import androidx.annotation.Nullable;

import com.buildmycar.app.modification.ModificationCategory;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Pieza del catálogo o personal, tal como la envía y la recibe la API. */
public final class Part {

    @Nullable
    private Long id;
    @Nullable
    private final String brand;
    private final String name;
    private final ModificationCategory category;
    private final BigDecimal price;
    @Nullable
    private String priceCheckedOn;
    @Nullable
    private final String url;
    private boolean own;

    public Part(@Nullable String brand, String name, ModificationCategory category, BigDecimal price,
            @Nullable String url) {
        this.brand = brand;
        this.name = name;
        this.category = category;
        this.price = price;
        this.url = url;
    }

    /** Null hasta que se guarda. */
    @Nullable
    public Long id() {
        return id;
    }

    @Nullable
    public String brand() {
        return brand;
    }

    public String name() {
        return name;
    }

    /** Marca y nombre juntos, o solo el nombre si no tiene marca. */
    public String fullName() {
        return brand == null ? name : brand + " " + name;
    }

    public ModificationCategory category() {
        return category;
    }

    public BigDecimal price() {
        return price;
    }

    /** Día en que se vio el precio en una tienda, o null si no se ha comprobado. */
    @Nullable
    public LocalDate priceCheckedOn() {
        return priceCheckedOn == null ? null : LocalDate.parse(priceCheckedOn);
    }

    @Nullable
    public String url() {
        return url;
    }

    /** Si es una pieza personal; las del catálogo son de solo lectura. */
    public boolean isOwn() {
        return own;
    }

    /** El catálogo distingue los precios comprobados de los estimados; el de una pieza personal es del usuario. */
    public boolean isEstimated() {
        return !own && priceCheckedOn == null;
    }
}
