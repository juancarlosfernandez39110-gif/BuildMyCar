package com.buildmycar.api.project;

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
public class ProjectController {

	private final ProjectService projects;

	public ProjectController(ProjectService projects) {
		this.projects = projects;
	}

	@GetMapping("/cars/{carId}/projects")
	public List<ProjectResponse> list(@CurrentUserId Long userId, @PathVariable Long carId) {
		return projects.list(userId, carId);
	}

	@PostMapping("/cars/{carId}/projects")
	@ResponseStatus(HttpStatus.CREATED)
	public ProjectResponse create(@CurrentUserId Long userId, @PathVariable Long carId,
			@Valid @RequestBody ProjectRequest request) {
		return projects.create(userId, carId, request);
	}

	@GetMapping("/projects")
	public List<ProjectOption> listAll(@CurrentUserId Long userId) {
		return projects.listAll(userId);
	}

	@GetMapping("/projects/{id}")
	public ProjectResponse get(@CurrentUserId Long userId, @PathVariable Long id) {
		return projects.get(userId, id);
	}

	@PutMapping("/projects/{id}")
	public ProjectResponse update(@CurrentUserId Long userId, @PathVariable Long id,
			@Valid @RequestBody ProjectRequest request) {
		return projects.update(userId, id, request);
	}

	@DeleteMapping("/projects/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@CurrentUserId Long userId, @PathVariable Long id) {
		projects.delete(userId, id);
	}
}
