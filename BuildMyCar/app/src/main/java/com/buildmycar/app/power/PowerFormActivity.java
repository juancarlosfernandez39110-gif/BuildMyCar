package com.buildmycar.app.power;

import android.view.View;
import android.widget.EditText;

import com.buildmycar.app.R;
import com.buildmycar.app.databinding.ActivityPowerFormBinding;
import com.buildmycar.app.network.ApiResult;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.DateField;
import com.buildmycar.app.ui.FormActivity;
import com.buildmycar.app.ui.Numbers;
import com.buildmycar.app.ui.Screens;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/** Los CV de antes y después de unas piezas. */
public class PowerFormActivity extends FormActivity<PowerGain> {

    private ActivityPowerFormBinding binding;
    private PowerFormViewModel model;

    @Override
    protected void createScreen() {
        binding = ActivityPowerFormBinding.inflate(getLayoutInflater());
        model = ApiViewModel.of(this, PowerFormViewModel.class);
        model.parts.observe(this, this::showParts);
        createForm(binding.getRoot(), binding.toolbar, binding.progress, binding.save, binding.error,
                Map.of("powerBefore", binding.powerBeforeLayout, "powerAfter", binding.powerAfterLayout,
                        "source", binding.sourceLayout, "measuredOn", binding.dateLayout),
                model, R.string.add_power_gain, R.string.edit_power_gain);

        acceptCosts(binding.powerBefore);
        acceptCosts(binding.powerAfter);
        DateField.bind(this, binding.date, R.string.power_date, model.measuredOn);
        binding.source.setSimpleItems(Stream.of(PowerSource.values())
                .map(source -> getString(source.label)).toArray(String[]::new));
        binding.source.setOnItemClickListener((parent, view, position, itemId) ->
                model.source = PowerSource.values()[position]);
        showSource();

        if (isEditing()) {
            binding.toolbar.inflateMenu(R.menu.power_gain);
            binding.toolbar.setOnMenuItemClickListener(item -> {
                Screens.confirmDelete(this, R.string.delete_power_gain_title, R.string.delete_power_gain_message,
                        () -> model.delete(id()));
                return true;
            });
        } else if (model.parts.getValue() == null) {
            loadParts(getIntent().getLongExtra(EXTRA_PARENT_ID, 0));
        }
    }

    @Override
    protected void fill(PowerGain gain) {
        binding.powerBefore.setText(PowerText.toEdit(gain.result().powerBefore()));
        if (gain.result().powerAfter() != null) {
            binding.powerAfter.setText(PowerText.toEdit(gain.result().powerAfter()));
        }
        model.source = gain.source();
        model.measuredOn.setValue(gain.measuredOn());
        gain.parts().forEach(part -> model.chosen.add(part.id()));
        showSource();
        loadParts(gain.carId());
    }

    @Override
    protected PowerGain read() {
        // Los dos campos se comprueban siempre, para marcar a la vez los dos errores.
        boolean readable = checkPower(binding.powerBefore, binding.powerBeforeLayout)
                & checkPower(binding.powerAfter, binding.powerAfterLayout);
        return !readable ? null : new PowerGain(PowerText.parse(text(binding.powerBefore)),
                PowerText.parse(text(binding.powerAfter)), model.source, model.measuredOn.getValue(),
                Set.copyOf(model.chosen));
    }

    /** Un campo vacío es legible: si es obligatorio, lo dice la API. */
    private boolean checkPower(EditText view, TextInputLayout layout) {
        String text = text(view);
        if (text == null || PowerText.parse(text) != null) {
            return true;
        }
        layout.setError(getString(R.string.invalid_power));
        return false;
    }

    private void showSource() {
        binding.source.setText(getString(model.source.label), false);
    }

    private void loadParts(long carId) {
        model.loadParts(carId);
    }

    private void showParts(ApiResult<List<PowerPart>> result) {
        binding.parts.removeAllViews();
        binding.partsMessage.setVisibility(View.GONE);
        if (result.isSuccess()) {
            result.data().forEach(this::addPart);
            if (result.data().isEmpty()) {
                showPartsMessage(R.string.power_parts_empty, null);
            }
        } else if (result.error() != null && !closedByServer(result.error())) {
            showPartsMessage(R.string.power_parts_failed, view -> loadParts(carId()));
        }
    }

    private void showPartsMessage(int text, View.OnClickListener onClick) {
        binding.partsMessage.setText(text);
        binding.partsMessage.setOnClickListener(onClick);
        binding.partsMessage.setClickable(onClick != null);
        binding.partsMessage.setVisibility(View.VISIBLE);
    }

    private void addPart(PowerPart part) {
        MaterialCheckBox box = new MaterialCheckBox(this);
        box.setText(getString(R.string.power_part, part.name(), part.projectName(), getString(part.status().label),
                part.actualTotal() == null ? getString(R.string.power_part_unpaid)
                        : Numbers.formatCost(part.actualTotal())));
        box.setChecked(model.chosen.contains(part.id()));
        box.setOnCheckedChangeListener((view, checked) -> {
            if (checked) {
                model.chosen.add(part.id());
            } else {
                model.chosen.remove(part.id());
            }
        });
        binding.parts.addView(box);
    }

    private long carId() {
        ApiResult<PowerGain> loaded = model.loading.getValue();
        return loaded != null && loaded.isSuccess() ? loaded.data().carId()
                : getIntent().getLongExtra(EXTRA_PARENT_ID, 0);
    }
}
