package com.buildmycar.api.social;

/** Un build compartido, para las listas. */
public record BuildSummary(Long id, String name, String brand, String model, int year, String username,
		Long coverPhotoId) {
}
