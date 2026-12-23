package com.buildmycar.api.project;

/** Un proyecto y su coche, para elegir entre todos los del usuario. */
public record ProjectOption(Long id, String name, String carBrand, String carModel) {
}
