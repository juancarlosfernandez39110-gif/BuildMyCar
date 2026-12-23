package com.buildmycar.app.social;

import android.app.Application;

import androidx.annotation.NonNull;

import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.ui.ApiViewModel;

public class ProfileViewModel extends ApiViewModel {

    final ApiRequest<Profile> profile = new ApiRequest<>();
    final ApiRequest<Void> reporting = new ApiRequest<>();

    private Report report;

    public ProfileViewModel(@NonNull Application application) {
        super(application);
    }

    void load(String username) {
        profile.run(api.profile(username));
    }

    void report(String username, Report newReport) {
        report = newReport;
        retryReport(username);
    }

    void retryReport(String username) {
        reporting.run(api.reportProfile(username, report));
    }
}
