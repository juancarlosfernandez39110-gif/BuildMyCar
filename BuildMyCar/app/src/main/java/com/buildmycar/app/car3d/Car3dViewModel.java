package com.buildmycar.app.car3d;

import android.app.Application;

import androidx.annotation.NonNull;

import com.buildmycar.app.garage.CarBrand;
import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.ui.ApiViewModel;

import java.util.List;

public class Car3dViewModel extends ApiViewModel {

    final ApiRequest<List<CarBrand>> brands = new ApiRequest<>();

    public Car3dViewModel(@NonNull Application application) {
        super(application);
        brands.run(api.carBrands());
    }
}
