package com.buildmycar.app.ui;

import androidx.annotation.Nullable;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;
import java.util.regex.Pattern;

/** Números e importes tal como se escriben y se leen en España. */
public final class Numbers {

    private static final Pattern INTEGER = Pattern.compile("\\d{1,9}");
    private static final Pattern COST = Pattern.compile("\\d{1,8}([.,]\\d{1,2})?");
    private static final Locale SPAIN = Locale.forLanguageTag("es-ES");

    public static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private Numbers() {
    }

    /** Null si el texto falta o no es un número entero. */
    @Nullable
    public static Integer parseInteger(@Nullable String text) {
        return text != null && INTEGER.matcher(text).matches() ? Integer.valueOf(text) : null;
    }

    /** Admite coma o punto decimal. Null si el texto falta o no es un importe válido. */
    @Nullable
    public static BigDecimal parseCost(@Nullable String text) {
        return text != null && COST.matcher(text).matches() ? new BigDecimal(text.replace(',', '.')) : null;
    }

    /** Importe para editarlo, por ejemplo 120,50. */
    public static String costToEdit(BigDecimal cost) {
        return cost.toPlainString().replace('.', ',');
    }

    /** Importe para mostrarlo, por ejemplo 1.200,50 €. */
    public static String formatCost(BigDecimal cost) {
        NumberFormat format = NumberFormat.getCurrencyInstance(SPAIN);
        format.setCurrency(Currency.getInstance("EUR"));
        return format.format(cost);
    }

    /** Porcentaje para mostrarlo, por ejemplo 59,7 %. Recibe 59.7, no 0.597. */
    public static String formatPercent(BigDecimal percent) {
        NumberFormat format = NumberFormat.getPercentInstance(SPAIN);
        format.setMaximumFractionDigits(1);
        return format.format(percent.divide(HUNDRED));
    }
}
