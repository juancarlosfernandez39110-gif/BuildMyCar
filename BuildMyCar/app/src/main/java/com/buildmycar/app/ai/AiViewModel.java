package com.buildmycar.app.ai;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.ui.ApiViewModel;

/** Cada petición a la IA cuesta dinero: solo se lanza cuando el usuario la pide. */
abstract class AiViewModel extends ApiViewModel {

    final ApiRequest<AiStatus> status = new ApiRequest<>();
    @Nullable
    private AiStatus latest;

    AiViewModel(@NonNull Application application) {
        super(application);
    }

    void loadStatus() {
        if (!status.isRunning()) {
            status.run(api.aiStatus());
        }
    }

    /** Lo último que se sabe, también mientras se actualiza; null si todavía no se sabe nada. */
    @Nullable
    AiStatus latestStatus() {
        if (status.getValue() != null && status.getValue().isSuccess()) {
            latest = status.getValue().data();
        }
        return latest;
    }

    boolean canAsk() {
        return latestStatus() != null && latestStatus().canAsk();
    }
}
