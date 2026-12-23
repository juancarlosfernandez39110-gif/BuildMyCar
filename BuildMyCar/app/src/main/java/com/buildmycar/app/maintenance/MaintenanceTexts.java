package com.buildmycar.app.maintenance;

import android.content.Context;

import androidx.annotation.Nullable;

import com.buildmycar.app.R;
import com.buildmycar.app.ui.Dates;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** Textos de los avisos y los kilómetros. */
public final class MaintenanceTexts {

    private static final Pattern KM = Pattern.compile("\\d{1,7}|\\d{1,3}(\\.\\d{3}){1,2}");
    private static final Locale SPAIN = Locale.forLanguageTag("es-ES");
    private static final String SEPARATOR = " · ";

    private MaintenanceTexts() {
    }

    /** Admite el punto de los miles, como 95.000. Null si el texto falta o no son kilómetros. */
    @Nullable
    public static Integer parseKm(@Nullable String text) {
        return text != null && KM.matcher(text).matches() ? Integer.valueOf(text.replace(".", "")) : null;
    }

    public static String km(Context context, int km) {
        return context.getString(R.string.maintenance_km, String.format(SPAIN, "%,d", km));
    }

    public static String title(Context context, MaintenanceType type, @Nullable String name) {
        return name == null ? context.getString(type.label) : name;
    }

    public static String title(Context context, Reminder reminder) {
        return title(context, reminder.type(), reminder.name());
    }

    /** Por ejemplo: «Ya toca · Venció el 3 de marzo de 2026 · A los 95.000 km (faltan 800 km)». */
    public static String due(Context context, Reminder reminder, LocalDate today) {
        List<String> texts = new ArrayList<>();
        switch (reminder.statusOn(today)) {
            case OVERDUE -> texts.add(context.getString(R.string.reminder_overdue));
            case SOON -> texts.add(context.getString(R.string.reminder_soon));
            case OK -> { }
        }
        LocalDate day = reminder.dueDay();
        if (day != null) {
            texts.add(day.equals(today) ? context.getString(R.string.reminder_today)
                    : context.getString(day.isBefore(today) ? R.string.reminder_was_due : R.string.reminder_due,
                            Dates.format(day)));
        }
        if (reminder.dueKm() != null) {
            texts.add(dueKm(context, km(context, reminder.dueKm()), reminder.kmLeft()));
        }
        return String.join(SEPARATOR, texts);
    }

    private static String dueKm(Context context, String due, @Nullable Integer left) {
        if (left == null) {
            return context.getString(R.string.reminder_due_km, due);
        }
        return left > 0 ? context.getString(R.string.reminder_due_km_left, due, km(context, left))
                : context.getString(R.string.reminder_due_km_over, due, km(context, -left));
    }

    /** Null si no se repite. */
    @Nullable
    public static String repeat(Context context, Reminder reminder) {
        String months = reminder.everyMonths() == null ? null : context.getResources()
                .getQuantityString(R.plurals.maintenance_months, reminder.everyMonths(), reminder.everyMonths());
        String km = reminder.everyKm() == null ? null : km(context, reminder.everyKm());
        if (months != null && km != null) {
            return context.getString(R.string.reminder_repeats_both, months, km);
        }
        return months == null && km == null ? null
                : context.getString(R.string.reminder_repeats, months == null ? km : months);
    }

    public static String record(Context context, MaintenanceRecord item) {
        String day = Dates.format(item.doneDay());
        return item.km() == null ? day : day + SEPARATOR + km(context, item.km());
    }
}
