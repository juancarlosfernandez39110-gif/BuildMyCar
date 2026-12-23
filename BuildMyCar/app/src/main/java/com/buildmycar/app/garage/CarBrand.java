package com.buildmycar.app.garage;

import java.util.List;

/** Una marca y sus modelos, tal como los sugiere la API. */
public record CarBrand(String brand, List<Model> models) {

    public record Model(String name, String body) {
    }
}
