package com.buildmycar.app.ai;

import android.app.Application;

import androidx.annotation.NonNull;

import com.buildmycar.app.network.ApiRequest;

public class SummaryViewModel extends AiViewModel {

    final ApiRequest<ProjectSummary> summary = new ApiRequest<>();

    public SummaryViewModel(@NonNull Application application) {
        super(application);
    }

    void ask(long projectId) {
        if (!summary.isRunning()) {
            summary.run(api.summary(projectId));
        }
    }
}
