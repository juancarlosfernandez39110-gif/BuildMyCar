package com.buildmycar.api.part;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.buildmycar.api.config.CurrentUserId;
import com.buildmycar.api.modification.ModificationCategory;
import com.buildmycar.api.modification.ModificationResponse;

@RestController
@RequestMapping("/api")
public class PartController {

	private final PartService parts;

	public PartController(PartService parts) {
		this.parts = parts;
	}

	@GetMapping("/parts")
	public PartSearchResponse search(@CurrentUserId Long userId,
			@RequestParam(required = false) @Size(max = 100) String search,
			@RequestParam(required = false) ModificationCategory category,
			@RequestParam(defaultValue = "false") boolean own) {
		return parts.search(userId, search, category, own);
	}

	@PostMapping("/parts")
	@ResponseStatus(HttpStatus.CREATED)
	public PartResponse create(@CurrentUserId Long userId, @Valid @RequestBody PartRequest request) {
		return parts.create(userId, request);
	}

	@GetMapping("/parts/{id}")
	public PartResponse get(@CurrentUserId Long userId, @PathVariable Long id) {
		return parts.get(userId, id);
	}

	@PutMapping("/parts/{id}")
	public PartResponse update(@CurrentUserId Long userId, @PathVariable Long id,
			@Valid @RequestBody PartRequest request) {
		return parts.update(userId, id, request);
	}

	@DeleteMapping("/parts/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@CurrentUserId Long userId, @PathVariable Long id) {
		parts.delete(userId, id);
	}

	@PostMapping("/projects/{projectId}/parts")
	@ResponseStatus(HttpStatus.CREATED)
	public ModificationResponse addToProject(@CurrentUserId Long userId, @PathVariable Long projectId,
			@Valid @RequestBody AddPartRequest request) {
		return parts.addToProject(userId, projectId, request);
	}
}
