package com.buildmycar.app.homologation;

import java.time.LocalDate;
import java.util.List;

/** La guía completa. checkedOn es el día en que se consultaron las fuentes, tal como lo envía la API. */
public record Guide(String checkedOn, List<Source> sources, List<Topic> topics) {

    public record Source(String title, String url) {
    }

    public LocalDate checkedDate() {
        return LocalDate.parse(checkedOn);
    }
}
