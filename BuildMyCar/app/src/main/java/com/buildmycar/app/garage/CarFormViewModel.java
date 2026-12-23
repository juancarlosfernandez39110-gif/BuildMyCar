package com.buildmycar.app.garage;

import android.app.Application;

import androidx.annotation.NonNull;

import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.ui.FormViewModel;
import com.buildmycar.app.ui.Suggestions;

import java.util.List;
import java.util.stream.Collectors;

import retrofit2.Call;

public class CarFormViewModel extends FormViewModel<Car> {

    final ApiRequest<List<CarBrand>> brands = new ApiRequest<>();

    public CarFormViewModel(@NonNull Application application) {
        super(application);
        brands.run(api.carBrands());
    }

    /** Vacía si la lista no ha llegado: las sugerencias son una ayuda y el formulario funciona sin ellas. */
    List<String> brandNames() {
        return loadedBrands().stream().map(CarBrand::brand).collect(Collectors.toList());
    }

    /** Vacía si la marca no está en la lista. */
    List<String> modelNames(String brand) {
        return loadedBrands().stream()
                .filter(item -> Suggestions.same(item.brand(), brand))
                .flatMap(item -> item.models().stream())
                .map(CarBrand.Model::name)
                .collect(Collectors.toList());
    }

    private List<CarBrand> loadedBrands() {
        return brands.getValue() != null && brands.getValue().isSuccess() ? brands.getValue().data() : List.of();
    }

    @Override
    protected Call<Car> loadCall(long id) {
        return api.car(id);
    }

    @Override
    protected Call<Car> createCall(long parentId, Car car) {
        return api.createCar(car);
    }

    @Override
    protected Call<Car> updateCall(long id, Car car) {
        return api.updateCar(id, car);
    }
}
