package com.buildmycar.api.car;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Marcas y modelos que se sugieren al añadir un coche. El usuario puede escribir otros. */
@RestController
@RequestMapping("/api/car-models")
public class CarModelController {

	private final List<CarBrandResponse> brands;

	public CarModelController(@Value("classpath:catalog/cars.csv") Resource file) throws IOException {
		brands = CarModelsFile.parse(file.getContentAsString(StandardCharsets.UTF_8));
	}

	@GetMapping
	public List<CarBrandResponse> list() {
		return brands;
	}
}
