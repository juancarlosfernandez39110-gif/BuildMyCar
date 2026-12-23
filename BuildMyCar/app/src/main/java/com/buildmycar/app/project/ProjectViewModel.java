package com.buildmycar.app.project;

import android.app.Application;

import androidx.annotation.NonNull;

import com.buildmycar.app.budget.Budget;
import com.buildmycar.app.modification.Modification;
import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.ui.ApiViewModel;

import java.util.List;

public class ProjectViewModel extends ApiViewModel {

    final ApiRequest<Project> project = new ApiRequest<>();
    final ApiRequest<List<Modification>> modifications = new ApiRequest<>();
    final ApiRequest<Budget> budget = new ApiRequest<>();
    final ApiRequest<Void> deleting = new ApiRequest<>();

    public ProjectViewModel(@NonNull Application application) {
        super(application);
    }

    void load(long id) {
        project.run(api.project(id));
        modifications.run(api.modifications(id));
        budget.run(api.projectBudget(id));
    }

    void delete(long id) {
        deleting.run(api.deleteProject(id));
    }
}
