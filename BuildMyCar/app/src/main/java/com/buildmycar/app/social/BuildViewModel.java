package com.buildmycar.app.social;

import android.app.Application;

import androidx.annotation.NonNull;

import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.ui.ApiViewModel;

public class BuildViewModel extends ApiViewModel {

    final ApiRequest<Build> build = new ApiRequest<>();
    final ApiRequest<Void> reporting = new ApiRequest<>();

    private Report report;

    public BuildViewModel(@NonNull Application application) {
        super(application);
    }

    void load(long id) {
        build.run(api.build(id));
    }

    void report(long id, Report newReport) {
        report = newReport;
        retryReport(id);
    }

    void retryReport(long id) {
        reporting.run(api.reportBuild(id, report));
    }
}
