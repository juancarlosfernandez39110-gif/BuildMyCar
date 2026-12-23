package com.buildmycar.app.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.math.BigDecimal;

public class NumbersTest {

    @Test
    public void costsAcceptCommaOrPoint() {
        assertEquals(new BigDecimal("120"), Numbers.parseCost("120"));
        assertEquals(new BigDecimal("120.50"), Numbers.parseCost("120,50"));
        assertEquals(new BigDecimal("0.5"), Numbers.parseCost("0.5"));
        assertEquals(new BigDecimal("99999999.99"), Numbers.parseCost("99999999,99"));
    }

    @Test
    public void ambiguousOrInvalidCostsAreRejected() {
        for (String text : new String[] {null, "", "1.200", "1.200,50", "1,234", "-5", "12,", ",5", "abc", "100000000"}) {
            assertNull(text, Numbers.parseCost(text));
        }
    }

    @Test
    public void costsAreShownInSpanishFormat() {
        assertEquals("12.345,50\u00a0€", Numbers.formatCost(new BigDecimal("12345.5")));
        assertEquals("120,50", Numbers.costToEdit(new BigDecimal("120.50")));
    }

    @Test
    public void percentagesAreShownInSpanishFormat() {
        assertEquals("59,7\u00a0%", Numbers.formatPercent(new BigDecimal("59.7")));
        assertEquals("130\u00a0%", Numbers.formatPercent(new BigDecimal("130.0")));
    }

    @Test
    public void integersRejectAnythingElse() {
        assertEquals(Integer.valueOf(2004), Numbers.parseInteger("2004"));
        assertNull(Numbers.parseInteger("20a4"));
        assertNull(Numbers.parseInteger("99999999999"));
        assertNull(Numbers.parseInteger(null));
    }
}
