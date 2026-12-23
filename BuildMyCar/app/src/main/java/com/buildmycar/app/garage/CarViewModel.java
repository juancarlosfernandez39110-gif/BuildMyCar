package com.buildmycar.app.garage;

import android.app.Application;

import androidx.annotation.NonNull;

import com.buildmycar.app.budget.Budget;
import com.buildmycar.app.maintenance.Maintenance;
import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.project.Project;
import com.buildmycar.app.ui.ApiViewModel;

import java.util.List;

public class CarViewModel extends ApiViewModel {

    final ApiRequest<Car> car = new ApiRequest<>();
    final ApiRequest<List<Project>> projects = new ApiRequest<>();
    final ApiRequest<Budget> budget = new ApiRequest<>();
    final ApiRequest<Maintenance> maintenance = new ApiRequest<>();
    final ApiRequest<Void> deleting = new ApiRequest<>();

    public CarViewModel(@NonNull Application application) {
        super(application);
    }

    void load(long id) {
        car.run(api.car(id));
        projects.run(api.projects(id));
        budget.run(api.carBudget(id));
        maintenance.run(api.maintenance(id));
    }

    void delete(long id) {
        deleting.run(api.deleteCar(id));
    }
}
