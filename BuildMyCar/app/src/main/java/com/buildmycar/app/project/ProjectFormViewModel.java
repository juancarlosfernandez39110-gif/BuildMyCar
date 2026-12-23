package com.buildmycar.app.project;

import android.app.Application;

import androidx.annotation.NonNull;

import com.buildmycar.app.ui.FormViewModel;

import retrofit2.Call;

public class ProjectFormViewModel extends FormViewModel<Project> {

    public ProjectFormViewModel(@NonNull Application application) {
        super(application);
    }

    @Override
    protected Call<Project> loadCall(long id) {
        return api.project(id);
    }

    @Override
    protected Call<Project> createCall(long carId, Project project) {
        return api.createProject(carId, project);
    }

    @Override
    protected Call<Project> updateCall(long id, Project project) {
        return api.updateProject(id, project);
    }
}
