package com.buildmycar.app.maintenance;

import android.view.View;
import android.widget.EditText;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.buildmycar.app.R;
import com.buildmycar.app.databinding.ActivityMaintenanceFormBinding;
import com.buildmycar.app.ui.Dates;
import com.buildmycar.app.ui.DayPicker;
import com.buildmycar.app.ui.FormActivity;
import com.buildmycar.app.ui.Screens;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Map;
import java.util.stream.Stream;

/** Lo común de los formularios de mantenimiento: comparten diseño y cada uno enseña sus campos. */
abstract class MaintenanceForm<T> extends FormActivity<T> {

    ActivityMaintenanceFormBinding binding;
    private MaintenanceFormViewModel<T> model;

    final void createForm(MaintenanceFormViewModel<T> model, Map<String, TextInputLayout> fields,
            @StringRes int createTitle, @StringRes int editTitle) {
        this.model = model;
        createForm(binding.getRoot(), binding.toolbar, binding.progress, binding.save, binding.error, fields, model,
                createTitle, editTitle);
        fields.values().forEach(field -> field.setVisibility(View.VISIBLE));
    }

    final void createType() {
        binding.type.setSimpleItems(Stream.of(MaintenanceType.values())
                .map(type -> getString(type.label)).toArray(String[]::new));
        binding.type.setOnItemClickListener((parent, view, position, itemId) ->
                showType(MaintenanceType.values()[position]));
        showType(model.type);
    }

    void showType(@Nullable MaintenanceType type) {
        model.type = type;
        binding.type.setText(type == null ? "" : getString(type.label), false);
        binding.nameLayout.setVisibility(type == MaintenanceType.OTHER ? View.VISIBLE : View.GONE);
    }

    final void createDay(boolean allowFuture) {
        DayPicker picker = new DayPicker(this, model.day, R.string.maintenance_day, allowFuture);
        binding.day.setOnClickListener(view -> picker.open());
        model.day.observe(this, day -> binding.day.setText(day == null ? null : Dates.format(day)));
    }

    final void createDeleteMenu(@StringRes int title, @StringRes int message, Runnable delete) {
        if (isEditing()) {
            binding.toolbar.inflateMenu(R.menu.modification);
            binding.toolbar.setOnMenuItemClickListener(item -> {
                Screens.confirmDelete(this, title, message, delete);
                return true;
            });
        }
    }

    /** Null salvo en el tipo OTHER, el único con nombre. */
    @Nullable
    final String name() {
        return model.type == MaintenanceType.OTHER ? text(binding.name) : null;
    }

    /** Marca el campo si no se puede leer. Vacío es legible: si es obligatorio, lo dice la API. */
    final boolean checkKm(EditText view, TextInputLayout layout) {
        String text = text(view);
        if (text == null || MaintenanceTexts.parseKm(text) != null) {
            return true;
        }
        layout.setError(getString(R.string.invalid_km));
        return false;
    }

    static void show(EditText view, @Nullable Integer number) {
        view.setText(number == null ? null : String.valueOf(number));
    }
}
