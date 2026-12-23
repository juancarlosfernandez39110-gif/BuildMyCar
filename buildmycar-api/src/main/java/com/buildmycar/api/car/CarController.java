package com.buildmycar.api.car;

import java.util.List;

import org.springframework.http.HttpStatus;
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

import com.buildmycar.api.config.CurrentUserId;

@RestController
@RequestMapping("/api/cars")
public class CarController {

	private final CarService cars;

	public CarController(CarService cars) {
		this.cars = cars;
	}

	@GetMapping
	public List<CarResponse> list(@CurrentUserId Long userId) {
		return cars.list(userId);
	}

	@GetMapping("/{id}")
	public CarResponse get(@CurrentUserId Long userId, @PathVariable Long id) {
		return cars.get(userId, id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public CarResponse create(@CurrentUserId Long userId, @Valid @RequestBody CarRequest request) {
		return cars.create(userId, request);
	}

	@PutMapping("/{id}")
	public CarResponse update(@CurrentUserId Long userId, @PathVariable Long id,
			@Valid @RequestBody CarRequest request) {
		return cars.update(userId, id, request);
	}

	@PutMapping("/{id}/look")
	public CarResponse changeLook(@CurrentUserId Long userId, @PathVariable Long id,
			@Valid @RequestBody CarLookRequest look) {
		return cars.changeLook(userId, id, look);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@CurrentUserId Long userId, @PathVariable Long id) {
		cars.delete(userId, id);
	}
}
