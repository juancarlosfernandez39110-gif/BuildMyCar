package com.buildmycar.app.ui;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Busca entre las opciones de un campo sin distinguir mayúsculas, tildes, espacios ni guiones. */
public final class Suggestions {

    private Suggestions() {
    }

    /** Las opciones que contienen lo escrito; primero, las que empiezan por ello. */
    public static List<String> matching(List<String> options, String text) {
        String wanted = simplify(text);
        List<String> found = options.stream()
                .filter(option -> simplify(option).contains(wanted))
                .collect(Collectors.toList());
        return Stream.concat(found.stream().filter(option -> simplify(option).startsWith(wanted)),
                        found.stream().filter(option -> !simplify(option).startsWith(wanted)))
                .collect(Collectors.toList());
    }

    public static boolean same(String one, String other) {
        return simplify(one).equals(simplify(other));
    }

    private static String simplify(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", "");
    }
}
