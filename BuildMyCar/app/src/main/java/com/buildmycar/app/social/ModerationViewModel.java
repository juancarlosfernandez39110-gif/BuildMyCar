package com.buildmycar.app.social;

import android.app.Application;

import androidx.annotation.NonNull;

import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.social.ModerationDecision.Decision;
import com.buildmycar.app.ui.ApiViewModel;

import java.util.List;

public class ModerationViewModel extends ApiViewModel {

    final ApiRequest<List<ReportedItem>> reports = new ApiRequest<>();
    final ApiRequest<Void> deciding = new ApiRequest<>();

    public ModerationViewModel(@NonNull Application application) {
        super(application);
    }

    void load() {
        reports.run(api.reports());
    }

    void decide(ReportedItem item, Decision decision) {
        ModerationDecision body = new ModerationDecision(decision);
        deciding.run(item.buildId() == null ? api.decideProfile(item.username(), body)
                : api.decideBuild(item.buildId(), body));
    }
}
