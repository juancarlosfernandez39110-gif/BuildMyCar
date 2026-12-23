package com.buildmycar.app.budget;

import android.app.Application;

import androidx.annotation.NonNull;

import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.ui.ApiViewModel;

public class BudgetViewModel extends ApiViewModel {

    final ApiRequest<Budget> budget = new ApiRequest<>();

    public BudgetViewModel(@NonNull Application application) {
        super(application);
    }

    void loadCar(long id) {
        budget.run(api.carBudget(id));
    }

    void loadProject(long id) {
        budget.run(api.projectBudget(id));
    }
}
