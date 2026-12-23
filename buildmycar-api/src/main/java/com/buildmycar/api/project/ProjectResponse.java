package com.buildmycar.api.project;

import java.time.Instant;

public record ProjectResponse(Long id, Long carId, String name, Instant createdAt) {

	public static ProjectResponse from(Project project) {
		return new ProjectResponse(project.getId(), project.getCarId(), project.getName(), project.getCreatedAt());
	}
}
