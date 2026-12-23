package com.buildmycar.api.car;

import java.util.List;

/** Una marca y sus modelos, para sugerirlos al añadir un coche. */
public record CarBrandResponse(String brand, List<Model> models) {

	public record Model(String name, CarBody body) {
	}
}
