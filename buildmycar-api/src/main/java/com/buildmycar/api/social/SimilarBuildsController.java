package com.buildmycar.api.social;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.buildmycar.api.config.CurrentUserId;

@RestController
public class SimilarBuildsController {

	private final SimilarBuildsService similar;

	public SimilarBuildsController(SimilarBuildsService similar) {
		this.similar = similar;
	}

	@GetMapping("/api/cars/{carId}/similar-builds")
	public SimilarBuildsResponse list(@CurrentUserId Long userId, @PathVariable Long carId) {
		return similar.of(userId, carId);
	}
}
