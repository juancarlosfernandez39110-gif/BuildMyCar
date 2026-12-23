package com.buildmycar.app.social;

import android.app.Application;

import androidx.annotation.NonNull;

import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.ui.ApiViewModel;

public class OwnProfileViewModel extends ApiViewModel {

    final ApiRequest<OwnProfileStatus> status = new ApiRequest<>();
    final ApiRequest<Void> deleting = new ApiRequest<>();

    public OwnProfileViewModel(@NonNull Application application) {
        super(application);
    }

    void load() {
        status.run(api.ownProfile());
    }

    void delete() {
        deleting.run(api.deleteProfile());
    }
}
