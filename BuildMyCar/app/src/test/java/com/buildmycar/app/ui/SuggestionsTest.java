package com.buildmycar.app.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

public class SuggestionsTest {

    @Test
    public void ignoresCaseAccentsAndPunctuation() {
        assertEquals(List.of("Citroën"), Suggestions.matching(List.of("BMW", "Citroën"), "citroe"));
        assertEquals(List.of("MX-5"), Suggestions.matching(List.of("CX-5", "MX-5"), "mx5"));
        assertTrue(Suggestions.same("SEAT", " seat"));
        assertFalse(Suggestions.same("SEAT", "Sea"));
    }

    @Test
    public void whatStartsLikeTheTextGoesFirst() {
        assertEquals(List.of("Astra", "Mastra"), Suggestions.matching(List.of("Mastra", "Corsa", "Astra"), "as"));
    }

    @Test
    public void withoutTextOffersEverything() {
        assertEquals(List.of("BMW", "Audi"), Suggestions.matching(List.of("BMW", "Audi"), " "));
    }
}
