package com.buildmycar.api.photo;

import java.time.Instant;
import java.time.LocalDate;

public record PhotoResponse(Long id, Long carId, Long projectId, String projectName, PhotoStage stage,
		LocalDate takenOn, int width, int height, Instant createdAt) {

	public static PhotoResponse from(Photo photo) {
		return new PhotoResponse(photo.getId(), photo.getCarId(), photo.getProjectId(), photo.getProjectName(),
				photo.getStage(), photo.getTakenOn(), photo.getWidth(), photo.getHeight(), photo.getCreatedAt());
	}
}
