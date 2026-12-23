package com.buildmycar.app.maintenance;

import android.app.Application;

import androidx.annotation.NonNull;

import retrofit2.Call;

/** Los kilómetros son del coche: nunca se crean, solo se ponen al día. */
public class MileageFormViewModel extends MaintenanceFormViewModel<Mileage> {

    public MileageFormViewModel(@NonNull Application application) {
        super(application);
    }

    @Override
    protected Call<Mileage> loadCall(long carId) {
        return api.mileage(carId);
    }

    @Override
    protected Call<Mileage> createCall(long carId, Mileage mileage) {
        return api.updateMileage(carId, mileage);
    }

    @Override
    protected Call<Mileage> updateCall(long carId, Mileage mileage) {
        return api.updateMileage(carId, mileage);
    }
}
