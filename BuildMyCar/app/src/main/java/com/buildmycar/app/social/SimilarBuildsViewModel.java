package com.buildmycar.app.social;

import android.app.Application;

import androidx.annotation.NonNull;

import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.ui.ApiViewModel;

public class SimilarBuildsViewModel extends ApiViewModel {

    final ApiRequest<SimilarBuilds> builds = new ApiRequest<>();

    public SimilarBuildsViewModel(@NonNull Application application) {
        super(application);
    }

    void load(long carId) {
        builds.run(api.similarBuilds(carId));
    }
}
