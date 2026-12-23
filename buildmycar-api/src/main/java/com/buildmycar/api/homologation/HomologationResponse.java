package com.buildmycar.api.homologation;

import java.time.LocalDate;
import java.util.List;

/** La guía completa. {@code checkedOn} es el día en que se consultaron las fuentes. */
public record HomologationResponse(LocalDate checkedOn, List<Source> sources, List<HomologationTopic> topics) {

	public record Source(String title, String url) {
	}
}
