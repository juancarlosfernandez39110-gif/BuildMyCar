package com.buildmycar.app.garage;

import com.buildmycar.app.R;
import com.buildmycar.app.databinding.ActivityCarFormBinding;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.FormActivity;
import com.buildmycar.app.ui.Numbers;
import com.buildmycar.app.ui.SearchWatcher;
import com.buildmycar.app.ui.SuggestionAdapter;

import java.util.Map;

public class CarFormActivity extends FormActivity<Car> {

    private ActivityCarFormBinding binding;

    @Override
    protected void createScreen() {
        CarFormViewModel model = ApiViewModel.of(this, CarFormViewModel.class);
        binding = ActivityCarFormBinding.inflate(getLayoutInflater());
        createForm(binding.getRoot(), binding.toolbar, binding.progress, binding.save, binding.error,
                Map.of("brand", binding.brandLayout, "model", binding.modelLayout, "year", binding.yearLayout,
                        "engine", binding.engineLayout, "licensePlate", binding.licensePlateLayout,
                        "notes", binding.notesLayout),
                model, R.string.add_car, R.string.edit_car);
        model.brands.observe(this, result -> {
            binding.brand.setAdapter(new SuggestionAdapter(this, model.brandNames()));
            suggestModels(model, String.valueOf(binding.brand.getText()));
        });
        binding.brand.addTextChangedListener(new SearchWatcher(brand -> suggestModels(model, brand)));
    }

    private void suggestModels(CarFormViewModel model, String brand) {
        binding.model.setAdapter(new SuggestionAdapter(this, model.modelNames(brand)));
    }

    @Override
    protected void fill(Car car) {
        // Con false no se abre la lista al rellenar el campo.
        binding.brand.setText(car.brand(), false);
        binding.model.setText(car.model(), false);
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
