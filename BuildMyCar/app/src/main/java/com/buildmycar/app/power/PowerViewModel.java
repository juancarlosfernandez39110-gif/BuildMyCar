package com.buildmycar.app.power;

import android.app.Application;

import androidx.annotation.NonNull;

import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.ui.ApiViewModel;

public class PowerViewModel extends ApiViewModel {

    final ApiRequest<CarPower> power = new ApiRequest<>();

    public PowerViewModel(@NonNull Application application) {
        super(application);
    }

    void load(long carId) {
        power.run(api.carPower(carId));
    }
}
