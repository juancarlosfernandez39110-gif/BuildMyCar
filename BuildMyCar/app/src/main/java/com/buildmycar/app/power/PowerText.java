package com.buildmycar.app.power;

import android.content.Context;

import androidx.annotation.Nullable;

import com.buildmycar.app.R;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.regex.Pattern;

/** Potencias tal como se escriben y se leen en España. */
final class PowerText {

    private static final Pattern POWER = Pattern.compile("\\d{1,4}([.,]\\d)?");
    private static final Locale SPAIN = Locale.forLanguageTag("es-ES");

    private PowerText() {
    }

    /** Por ejemplo, 150,5 CV. */
    static String format(Context context, BigDecimal power) {
        return context.getString(R.string.power_hp, number(power));
    }

    /** Potencia para editarla, por ejemplo 150,5. */
    static String toEdit(BigDecimal power) {
        return power.stripTrailingZeros().toPlainString().replace('.', ',');
    }

    /** Admite coma o punto decimal. Null si el texto falta o no es una potencia válida. */
    @Nullable
    static BigDecimal parse(@Nullable String text) {
        return text != null && POWER.matcher(text).matches() ? new BigDecimal(text.replace(',', '.')) : null;
    }

    private static String number(BigDecimal power) {
        NumberFormat format = NumberFormat.getNumberInstance(SPAIN);
        format.setMaximumFractionDigits(1);
        return format.format(power);
    }
}
