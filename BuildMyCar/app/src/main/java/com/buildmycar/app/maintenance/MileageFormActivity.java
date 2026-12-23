package com.buildmycar.app.maintenance;

import com.buildmycar.app.R;
import com.buildmycar.app.databinding.ActivityMaintenanceFormBinding;
import com.buildmycar.app.ui.ApiViewModel;

import java.util.Map;

/** Kilómetros actuales de un coche. El id que recibe es el del coche. */
public class MileageFormActivity extends MaintenanceForm<Mileage> {

    @Override
    protected void createScreen() {
        binding = ActivityMaintenanceFormBinding.inflate(getLayoutInflater());
        createForm(ApiViewModel.of(this, MileageFormViewModel.class), Map.of("km", binding.kmLayout),
                R.string.mileage, R.string.mileage);
        binding.kmLayout.setHint(R.string.mileage);
    }

    @Override
    protected void fill(Mileage mileage) {
        show(binding.km, mileage.km());
    }

    @Override
    protected Mileage read() {
        return checkKm(binding.km, binding.kmLayout)
                ? new Mileage(MaintenanceTexts.parseKm(text(binding.km)), null) : null;
    }
}
