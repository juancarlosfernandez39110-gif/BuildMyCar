package com.buildmycar.app.maintenance;

import androidx.annotation.Nullable;

import com.buildmycar.app.R;
import com.buildmycar.app.databinding.ActivityMaintenanceFormBinding;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.Numbers;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Map;

/** Alta y edición de un aviso. */
public class ReminderFormActivity extends MaintenanceForm<Reminder> {

    private ReminderFormViewModel model;

    @Override
    protected void createScreen() {
        binding = ActivityMaintenanceFormBinding.inflate(getLayoutInflater());
        model = ApiViewModel.of(this, ReminderFormViewModel.class);
        createForm(model, Map.of("type", binding.typeLayout, "name", binding.nameLayout, "dueOn", binding.dayLayout,
                "dueKm", binding.kmLayout, "everyMonths", binding.everyMonthsLayout,
                "everyKm", binding.everyKmLayout), R.string.add_reminder, R.string.edit_reminder);
        binding.typeLayout.setHint(R.string.reminder_type);
        binding.dayLayout.setHelperText(getString(R.string.reminder_day_help));
        binding.kmLayout.setHint(R.string.reminder_km);
        createType();
        createDay(true);
        createClearButton();
        createDeleteMenu(R.string.delete_reminder_title, R.string.delete_reminder_message, () -> model.delete(id()));
    }

    /** La fecha es opcional: si basta con los kilómetros, se puede quitar. */
    private void createClearButton() {
        TextInputLayout layout = binding.dayLayout;
        layout.setEndIconMode(TextInputLayout.END_ICON_CUSTOM);
        layout.setEndIconDrawable(R.drawable.ic_clear);
        layout.setEndIconContentDescription(R.string.clear_day);
        layout.setEndIconOnClickListener(view -> model.day.setValue(null));
        model.day.observe(this, day -> layout.setEndIconVisible(day != null));
    }

    @Override
    void showType(@Nullable MaintenanceType type) {
        super.showType(type);
        binding.typeLayout.setHelperText(type == null ? null : switch (type) {
            case OIL -> getString(R.string.reminder_oil_help);
            case ITV -> getString(R.string.reminder_itv_help);
            case TIMING_BELT -> getString(R.string.reminder_timing_belt_help);
            default -> null;
        });
    }

    @Override
    protected void fill(Reminder reminder) {
        showType(reminder.type());
        binding.name.setText(reminder.name());
        model.day.setValue(reminder.dueDay());
        show(binding.km, reminder.dueKm());
        show(binding.everyMonths, reminder.everyMonths());
        show(binding.everyKm, reminder.everyKm());
    }

    @Override
    protected Reminder read() {
        boolean readable = checkKm(binding.km, binding.kmLayout);
        readable &= checkKm(binding.everyKm, binding.everyKmLayout);
        String months = text(binding.everyMonths);
        if (months != null && Numbers.parseInteger(months) == null) {
            binding.everyMonthsLayout.setError(getString(R.string.invalid_number));
            readable = false;
        }
        return !readable ? null : new Reminder(model.type, name(), model.day.getValue(),
                MaintenanceTexts.parseKm(text(binding.km)), Numbers.parseInteger(months),
                MaintenanceTexts.parseKm(text(binding.everyKm)));
    }
}
