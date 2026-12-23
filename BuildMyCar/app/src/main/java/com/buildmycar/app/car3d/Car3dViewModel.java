package com.buildmycar.app.car3d;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.buildmycar.app.garage.Car;
import com.buildmycar.app.garage.CarBrand;
import com.buildmycar.app.modification.Modification;
import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.ui.ApiViewModel;

import java.util.List;

public class Car3dViewModel extends ApiViewModel {

    final ApiRequest<List<CarBrand>> brands = new ApiRequest<>();
    final ApiRequest<List<Modification>> modifications = new ApiRequest<>();

    final ApiRequest<Car> saving = new ApiRequest<>();
    /** Lo último elegido aquí, para no perderlo al girar el móvil; null si no se ha cambiado nada. */
    @Nullable
    private CarLook changedLook;

    public Car3dViewModel(@NonNull Application application) {
        super(application);
        brands.run(api.carBrands());
    }

    /** Al girar el móvil no se vuelven a pedir. */
    void loadModifications(long carId) {
        if (modifications.getValue() == null) {
            modifications.run(api.carModifications(carId));
        }
    }

    CarLook lookOr(CarLook initial) {
        return changedLook == null ? initial : changedLook;
    }

    void save(long carId, CarLook look) {
        changedLook = look;
        saving.run(api.changeCarLook(carId, look));
    }
}
