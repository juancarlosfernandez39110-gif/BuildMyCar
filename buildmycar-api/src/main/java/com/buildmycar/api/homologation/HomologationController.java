package com.buildmycar.api.homologation;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.buildmycar.api.config.CurrentUserId;

@RestController
@RequestMapping("/api")
public class HomologationController {

	private final HomologationService homologation;

	public HomologationController(HomologationService homologation) {
		this.homologation = homologation;
	}

	@GetMapping("/homologation")
	public HomologationResponse guide() {
		return homologation.guide();
	}

	@GetMapping("/homologation/part")
	public PartHomologationResponse ofPart(@RequestParam String name) {
		return homologation.ofPart(name);
	}

	@GetMapping("/projects/{projectId}/homologation")
	public ProjectHomologationResponse ofProject(@CurrentUserId Long userId, @PathVariable Long projectId) {
		return homologation.ofProject(userId, projectId);
	}
}
