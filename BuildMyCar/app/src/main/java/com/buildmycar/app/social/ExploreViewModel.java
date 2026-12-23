package com.buildmycar.app.social;

import android.app.Application;

import androidx.annotation.NonNull;

import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.ui.ApiViewModel;

public class ExploreViewModel extends ApiViewModel {

    final ApiRequest<BuildSearch> builds = new ApiRequest<>();

    String text = "";

    public ExploreViewModel(@NonNull Application application) {
        super(application);
    }

    void load() {
        builds.run(api.builds(text.isEmpty() ? null : text));
    }
}
