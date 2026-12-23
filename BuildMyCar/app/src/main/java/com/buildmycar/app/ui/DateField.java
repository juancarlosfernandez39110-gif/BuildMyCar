package com.buildmycar.app.ui;

import android.widget.TextView;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.MutableLiveData;

import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointBackward;
import com.google.android.material.datepicker.MaterialDatePicker;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

/** Campo que muestra una fecha y, al pulsarlo, abre un calendario. Uno por pantalla. */
public final class DateField {

    private static final String PICKER = "date";

    private DateField() {
    }

    /** Sin días futuros. */
    public static void bind(AppCompatActivity screen, TextView field, @StringRes int title,
            MutableLiveData<LocalDate> date) {
        bind(screen, field, title, date, false);
    }

    /** La fecha puede ser null: el campo queda vacío. */
    public static void bind(AppCompatActivity screen, TextView field, @StringRes int title,
            MutableLiveData<LocalDate> date, boolean allowFuture) {
        date.observe(screen, value -> field.setText(value == null ? null : Dates.format(value)));
        field.setOnClickListener(view -> open(screen, title, date, allowFuture));
        // Al girar la pantalla, Android vuelve a crear el calendario, pero sin su respuesta.
        if (screen.getSupportFragmentManager().findFragmentByTag(PICKER) instanceof MaterialDatePicker<?> open) {
            open.addOnPositiveButtonClickListener(day -> date.setValue(toDate((Long) day)));
        }
    }

    /** El calendario trabaja con días en UTC. */
    private static void open(AppCompatActivity screen, @StringRes int title, MutableLiveData<LocalDate> date,
            boolean allowFuture) {
        LocalDate current = date.getValue();
        MaterialDatePicker.Builder<Long> builder = MaterialDatePicker.Builder.datePicker()
                .setTitleText(title)
                .setSelection(current == null ? null : current.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli());
        if (!allowFuture) {
            builder.setCalendarConstraints(new CalendarConstraints.Builder()
                    .setValidator(DateValidatorPointBackward.now())
                    .build());
        }
        MaterialDatePicker<Long> picker = builder.build();
        picker.addOnPositiveButtonClickListener(day -> date.setValue(toDate(day)));
        picker.show(screen.getSupportFragmentManager(), PICKER);
    }

    private static LocalDate toDate(Long day) {
        return Instant.ofEpochMilli(day).atZone(ZoneOffset.UTC).toLocalDate();
    }
}
