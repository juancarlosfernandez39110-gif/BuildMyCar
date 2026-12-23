package com.buildmycar.api.wishlist;

import jakarta.validation.constraints.NotNull;

/** Proyecto al que pasa una pieza de la lista de deseos. */
public record MoveToProjectRequest(
		@NotNull(message = "Indica el proyecto")
		Long projectId) {
}
