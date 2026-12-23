package com.buildmycar.api.modification;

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
public class ModificationController {

	private final ModificationService modifications;

	public ModificationController(ModificationService modifications) {
		this.modifications = modifications;
	}

	@GetMapping("/projects/{projectId}/modifications")
	public List<ModificationResponse> list(@CurrentUserId Long userId, @PathVariable Long projectId) {
		return modifications.list(userId, projectId);
	}

	@GetMapping("/cars/{carId}/modifications")
	public List<ModificationResponse> listOfCar(@CurrentUserId Long userId, @PathVariable Long carId) {
		return modifications.listOfCar(userId, carId);
	}

	@PostMapping("/projects/{projectId}/modifications")
	@ResponseStatus(HttpStatus.CREATED)
	public ModificationResponse create(@CurrentUserId Long userId, @PathVariable Long projectId,
			@Valid @RequestBody ModificationRequest request) {
		return modifications.create(userId, projectId, request);
	}

	@GetMapping("/modifications/{id}")
	public ModificationResponse get(@CurrentUserId Long userId, @PathVariable Long id) {
		return modifications.get(userId, id);
	}

	@PutMapping("/modifications/{id}")
	public ModificationResponse update(@CurrentUserId Long userId, @PathVariable Long id,
			@Valid @RequestBody ModificationRequest request) {
		return modifications.update(userId, id, request);
	}

	@DeleteMapping("/modifications/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@CurrentUserId Long userId, @PathVariable Long id) {
		modifications.delete(userId, id);
	}
}
