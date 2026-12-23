package com.buildmycar.app.homologation;

import android.app.Application;

import androidx.annotation.NonNull;

import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.ui.ApiViewModel;

public class HomologationViewModel extends ApiViewModel {

    final ApiRequest<Guide> guide = new ApiRequest<>();
    final ApiRequest<ProjectHomologation> project = new ApiRequest<>();

    public HomologationViewModel(@NonNull Application application) {
        super(application);
    }

    void loadGuide() {
        guide.run(api.homologation());
    }

    void loadProject(long id) {
        project.run(api.projectHomologation(id));
    }
}
