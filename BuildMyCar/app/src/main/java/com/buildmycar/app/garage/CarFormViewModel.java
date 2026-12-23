package com.buildmycar.app.garage;

import android.app.Application;

import androidx.annotation.NonNull;

import com.buildmycar.app.ui.FormViewModel;

import retrofit2.Call;

public class CarFormViewModel extends FormViewModel<Car> {

    public CarFormViewModel(@NonNull Application application) {
        super(application);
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
