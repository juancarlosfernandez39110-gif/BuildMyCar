package com.buildmycar.api.car;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cars")
public class CarController {

	private final CarService cars;

	public CarController(CarService cars) {
		this.cars = cars;
	}

	@GetMapping
	public List<CarResponse> list(@AuthenticationPrincipal Jwt jwt) {
		return cars.list(userId(jwt));
	}

	@GetMapping("/{id}")
	public CarResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
		return cars.get(userId(jwt), id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public CarResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CarRequest request) {
		return cars.create(userId(jwt), request);
	}

	@PutMapping("/{id}")
	public CarResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
			@Valid @RequestBody CarRequest request) {
		return cars.update(userId(jwt), id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
		cars.delete(userId(jwt), id);
	}

	private static Long userId(Jwt jwt) {
		return Long.valueOf(jwt.getSubject());
	}
}
