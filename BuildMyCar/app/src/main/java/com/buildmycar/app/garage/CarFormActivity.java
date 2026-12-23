package com.buildmycar.app.garage;

import androidx.lifecycle.ViewModelProvider;

import com.buildmycar.app.R;
import com.buildmycar.app.databinding.ActivityCarFormBinding;
import com.buildmycar.app.ui.FormActivity;
import com.buildmycar.app.ui.Numbers;

import java.util.Map;

public class CarFormActivity extends FormActivity<Car> {

    private ActivityCarFormBinding binding;

    @Override
    protected void createScreen() {
        binding = ActivityCarFormBinding.inflate(getLayoutInflater());
        createForm(binding.getRoot(), binding.toolbar, binding.progress, binding.save, binding.error,
                Map.of("brand", binding.brandLayout, "model", binding.modelLayout, "year", binding.yearLayout,
                        "engine", binding.engineLayout, "licensePlate", binding.licensePlateLayout,
                        "notes", binding.notesLayout),
                new ViewModelProvider(this).get(CarFormViewModel.class), R.string.add_car, R.string.edit_car);
    }

    @Override
    protected void fill(Car car) {
        binding.brand.setText(car.brand());
        binding.model.setText(car.model());
        binding.year.setText(String.valueOf(car.year()));
        binding.engine.setText(car.engine());
        binding.licensePlate.setText(car.licensePlate());
        binding.notes.setText(car.notes());
    }

    @Override
    protected Car read() {
        String yearText = text(binding.year);
        Integer year = Numbers.parseInteger(yearText);
        if (yearText != null && year == null) {
            binding.yearLayout.setError(getString(R.string.invalid_year));
            return null;
        }
        return new Car(text(binding.brand), text(binding.model), year, text(binding.engine),
                text(binding.licensePlate), text(binding.notes));
    }
}
