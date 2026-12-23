package com.buildmycar.app.maintenance;

import android.content.Context;
import android.content.Intent;

import com.buildmycar.app.R;
import com.buildmycar.app.databinding.ActivityMaintenanceFormBinding;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.Numbers;
import com.google.android.material.textfield.TextInputLayout;

import java.util.HashMap;
import java.util.Map;

/** Lo que ya se ha hecho y lo que costó: suelto, desde un aviso o para corregirlo. */
public class RecordFormActivity extends MaintenanceForm<MaintenanceRecord> {

    private static final String EXTRA_REMINDER = "reminder";

    private RecordFormViewModel model;

    public static Intent ofCar(Context context, long carId) {
        return new Intent(context, RecordFormActivity.class).putExtra(EXTRA_PARENT_ID, carId);
    }

    /** Para marcar el aviso como hecho; su título se enseña en la pantalla. */
    public static Intent ofReminder(Context context, long reminderId, String title) {
        return new Intent(context, RecordFormActivity.class)
                .putExtra(EXTRA_PARENT_ID, reminderId)
                .putExtra(EXTRA_REMINDER, title);
    }

    @Override
    protected void createScreen() {
        binding = ActivityMaintenanceFormBinding.inflate(getLayoutInflater());
        model = ApiViewModel.of(this, RecordFormViewModel.class);
        String reminder = getIntent().getStringExtra(EXTRA_REMINDER);
        model.ofReminder = reminder != null;
        Map<String, TextInputLayout> fields = new HashMap<>(Map.of("doneOn", binding.dayLayout,
                "km", binding.kmLayout, "cost", binding.costLayout));
        if (!model.ofReminder) {
            fields.put("type", binding.typeLayout);
            fields.put("name", binding.nameLayout);
        }
        createForm(model, fields, model.ofReminder ? R.string.reminder_done : R.string.add_record,
                R.string.edit_record);
        binding.toolbar.setSubtitle(reminder);
        binding.typeLayout.setHint(R.string.record_type);
        binding.kmLayout.setHint(R.string.record_km);
        acceptCosts(binding.cost);
        if (!model.ofReminder) {
            createType();
        }
        createDay(false);
        createDeleteMenu(R.string.delete_record_title, R.string.delete_record_message, () -> model.delete(id()));
    }

    @Override
    protected void fill(MaintenanceRecord item) {
        showType(item.type());
        binding.name.setText(item.name());
        model.day.setValue(item.doneDay());
        show(binding.km, item.km());
        binding.cost.setText(Numbers.costToEdit(item.cost()));
    }

    @Override
    protected MaintenanceRecord read() {
        boolean readable = checkKm(binding.km, binding.kmLayout);
        readable &= checkCost(binding.cost, binding.costLayout);
        return !readable ? null : new MaintenanceRecord(model.type, name(), model.day.getValue(),
                MaintenanceTexts.parseKm(text(binding.km)), Numbers.parseCost(text(binding.cost)));
    }
}
