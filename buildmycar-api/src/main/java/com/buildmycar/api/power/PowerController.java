package com.buildmycar.api.power;

import java.util.List;

import jakarta.validation.Valid;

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

import com.buildmycar.api.config.CurrentUserId;

@RestController
@RequestMapping("/api")
public class PowerController {

	private final PowerService power;

	public PowerController(PowerService power) {
		this.power = power;
	}

	@GetMapping("/cars/{carId}/power-gains")
	public CarPowerResponse ofCar(@CurrentUserId Long userId, @PathVariable Long carId) {
		return power.ofCar(userId, carId);
	}

	@GetMapping("/cars/{carId}/power-gains/parts")
	public List<PowerPart> parts(@CurrentUserId Long userId, @PathVariable Long carId) {
		return power.parts(userId, carId);
	}

	@PostMapping("/cars/{carId}/power-gains")
	@ResponseStatus(HttpStatus.CREATED)
	public PowerGainResponse create(@CurrentUserId Long userId, @PathVariable Long carId,
			@Valid @RequestBody PowerGainRequest request) {
		return power.create(userId, carId, request);
	}

	@GetMapping("/power-gains/{id}")
	public PowerGainResponse get(@CurrentUserId Long userId, @PathVariable Long id) {
		return power.get(userId, id);
	}

	@PutMapping("/power-gains/{id}")
	public PowerGainResponse update(@CurrentUserId Long userId, @PathVariable Long id,
			@Valid @RequestBody PowerGainRequest request) {
		return power.update(userId, id, request);
	}

	@DeleteMapping("/power-gains/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@CurrentUserId Long userId, @PathVariable Long id) {
		power.delete(userId, id);
	}
}
