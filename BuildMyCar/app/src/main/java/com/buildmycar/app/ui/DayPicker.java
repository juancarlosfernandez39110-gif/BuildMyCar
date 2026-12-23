package com.buildmycar.app.ui;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.MutableLiveData;

import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointBackward;
import com.google.android.material.datepicker.MaterialDatePicker;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

/** Calendario para elegir un día. Trabaja en UTC, como el de Material. */
public final class DayPicker {

    private static final String TAG = "date";

    private final AppCompatActivity screen;
    private final MutableLiveData<LocalDate> day;
    @StringRes
    private final int title;
    private final boolean allowFuture;

    /** Se crea con la pantalla: al girarla, Android vuelve a abrir el calendario, pero sin su respuesta. */
    public DayPicker(AppCompatActivity screen, MutableLiveData<LocalDate> day, @StringRes int title,
            boolean allowFuture) {
        this.screen = screen;
        this.day = day;
        this.title = title;
        this.allowFuture = allowFuture;
        if (screen.getSupportFragmentManager().findFragmentByTag(TAG) instanceof MaterialDatePicker<?> open) {
            open.addOnPositiveButtonClickListener(date -> onChosen((Long) date));
        }
    }

    public void open() {
        LocalDate date = day.getValue();
        MaterialDatePicker.Builder<Long> builder = MaterialDatePicker.Builder.datePicker()
                .setTitleText(title)
                .setSelection(date == null ? null : date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli());
        if (!allowFuture) {
            builder.setCalendarConstraints(new CalendarConstraints.Builder()
                    .setValidator(DateValidatorPointBackward.now())
                    .build());
        }
        MaterialDatePicker<Long> picker = builder.build();
        picker.addOnPositiveButtonClickListener(this::onChosen);
        picker.show(screen.getSupportFragmentManager(), TAG);
    }

    private void onChosen(Long date) {
        day.setValue(Instant.ofEpochMilli(date).atZone(ZoneOffset.UTC).toLocalDate());
    }
}
