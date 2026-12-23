package com.buildmycar.app.ui;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Fechas tal como se escriben en España. */
public final class Dates {

    private static final DateTimeFormatter LONG =
            DateTimeFormatter.ofPattern("d 'de' MMMM 'de' uuuu", Locale.forLanguageTag("es-ES"));

    private Dates() {
    }

    /** Por ejemplo, 3 de marzo de 2026. */
    public static String format(LocalDate date) {
        return LONG.format(date);
    }
}
