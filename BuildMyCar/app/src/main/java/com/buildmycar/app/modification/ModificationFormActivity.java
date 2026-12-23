package com.buildmycar.app.modification;

import android.text.method.DigitsKeyListener;
import android.view.View;
import android.widget.EditText;

import androidx.lifecycle.ViewModelProvider;

import com.buildmycar.app.R;
import com.buildmycar.app.databinding.ActivityModificationFormBinding;
import com.buildmycar.app.ui.FormActivity;
import com.buildmycar.app.ui.Numbers;
import com.buildmycar.app.ui.Screens;
import com.google.android.material.textfield.TextInputLayout;

import java.math.BigDecimal;
import java.util.Map;
import java.util.stream.Stream;

public class ModificationFormActivity extends FormActivity<Modification> {

    private ActivityModificationFormBinding binding;
    private ModificationFormViewModel model;

    @Override
    protected void createScreen() {
        binding = ActivityModificationFormBinding.inflate(getLayoutInflater());
        model = new ViewModelProvider(this).get(ModificationFormViewModel.class);
        createForm(binding.getRoot(), binding.toolbar, binding.progress, binding.save, binding.error,
                Map.of("name", binding.nameLayout, "category", binding.categoryLayout, "status", binding.statusLayout,
                        "quantity", binding.quantityLayout, "plannedCost", binding.plannedCostLayout,
                        "actualCost", binding.actualCostLayout),
                model, R.string.add_modification, R.string.edit_modification);

        // El teclado numérico solo acepta el punto; en España los decimales se escriben con coma.
        binding.plannedCost.setKeyListener(DigitsKeyListener.getInstance("0123456789.,"));
        binding.actualCost.setKeyListener(DigitsKeyListener.getInstance("0123456789.,"));

        binding.category.setSimpleItems(Stream.of(ModificationCategory.values())
                .map(category -> getString(category.label)).toArray(String[]::new));
        binding.category.setOnItemClickListener((parent, view, position, itemId) ->
                model.category = ModificationCategory.values()[position]);
        binding.status.setSimpleItems(Stream.of(ModificationStatus.values())
                .map(status -> getString(status.label)).toArray(String[]::new));
        binding.status.setOnItemClickListener((parent, view, position, itemId) -> {
            model.status = ModificationStatus.values()[position];
            showSelection();
        });
        showSelection();

        if (isEditing()) {
            binding.toolbar.inflateMenu(R.menu.modification);
            binding.toolbar.setOnMenuItemClickListener(item -> {
                Screens.confirmDelete(this, R.string.delete_modification_title, R.string.delete_modification_message,
                        () -> model.delete(id()));
                return true;
            });
        }
    }

    @Override
    protected void fill(Modification modification) {
        model.category = modification.category();
        model.status = modification.status();
        binding.name.setText(modification.name());
        binding.quantity.setText(String.valueOf(modification.quantity()));
        binding.plannedCost.setText(Numbers.costToEdit(modification.plannedCost()));
        if (modification.actualCost() != null) {
            binding.actualCost.setText(Numbers.costToEdit(modification.actualCost()));
        }
        showSelection();
    }

    @Override
    protected Modification read() {
        boolean planned = model.status == ModificationStatus.PLANNED;
        String quantityText = text(binding.quantity);
        Integer quantity = Numbers.parseInteger(quantityText);
        boolean readable = true;
        if (quantityText != null && quantity == null) {
            binding.quantityLayout.setError(getString(R.string.invalid_number));
            readable = false;
        }
        readable &= checkCost(binding.plannedCost, binding.plannedCostLayout);
        readable &= planned || checkCost(binding.actualCost, binding.actualCostLayout);
        if (!readable) {
            return null;
        }
        BigDecimal actualCost = planned ? null : Numbers.parseCost(text(binding.actualCost));
        return new Modification(text(binding.name), model.category, model.status, quantity,
                Numbers.parseCost(text(binding.plannedCost)), actualCost);
    }

    /** Un importe vacío es legible: si es obligatorio, lo dice la API. */
    private boolean checkCost(EditText view, TextInputLayout layout) {
        String text = text(view);
        if (text == null || Numbers.parseCost(text) != null) {
            return true;
        }
        layout.setError(getString(R.string.invalid_cost));
        return false;
    }

    private void showSelection() {
        binding.category.setText(model.category == null ? "" : getString(model.category.label), false);
        binding.status.setText(getString(model.status.label), false);
        binding.actualCostLayout.setVisibility(
                model.status == ModificationStatus.PLANNED ? View.GONE : View.VISIBLE);
    }
}
