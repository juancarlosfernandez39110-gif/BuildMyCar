package com.buildmycar.app.garage;

import android.app.Application;

import androidx.annotation.NonNull;

import com.buildmycar.app.maintenance.CarReminder;
import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.ui.ApiViewModel;

import java.util.List;

public class GarageViewModel extends ApiViewModel {

    final ApiRequest<List<Car>> cars = new ApiRequest<>();
    final ApiRequest<List<CarReminder>> reminders = new ApiRequest<>();
    final ApiRequest<Void> logout = new ApiRequest<>();

    public GarageViewModel(@NonNull Application application) {
        super(application);
    }

    void load() {
        cars.run(api.cars());
        reminders.run(api.reminders());
    }

    void logout() {
        logout.run(api.logout());
    }
}
