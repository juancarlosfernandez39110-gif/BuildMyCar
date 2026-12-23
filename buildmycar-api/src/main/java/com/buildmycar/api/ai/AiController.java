package com.buildmycar.api.ai;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.buildmycar.api.config.CurrentUserId;

/** Las ayudas son POST aunque no guarden nada en el proyecto, porque cada petición cuesta dinero y no debe repetirse sola. */
@RestController
@RequestMapping("/api")
public class AiController {

	private final AiService ai;

	public AiController(AiService ai) {
		this.ai = ai;
	}

	@GetMapping("/ai")
	public AiStatusResponse status(@CurrentUserId Long userId) {
		return ai.status(userId);
	}

	@PostMapping("/projects/{projectId}/ai/suggestions")
	public SuggestionsResponse suggest(@CurrentUserId Long userId, @PathVariable Long projectId,
			@Valid @RequestBody SuggestionsRequest request) {
		return ai.suggest(userId, projectId, request);
	}

	@PostMapping("/projects/{projectId}/ai/summary")
	public SummaryResponse summarize(@CurrentUserId Long userId, @PathVariable Long projectId) {
		return ai.summarize(userId, projectId);
	}
}
