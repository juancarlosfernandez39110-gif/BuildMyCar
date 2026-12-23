package com.buildmycar.app.ai;

import android.app.Application;

import androidx.annotation.NonNull;

import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.ui.ApiViewModel;

/** Cada petición a la IA cuesta dinero: solo se lanza cuando el usuario la pide. */
abstract class AiViewModel extends ApiViewModel {

    final ApiRequest<AiStatus> status = new ApiRequest<>();

    AiViewModel(@NonNull Application application) {
        super(application);
    }

    /** Las pantallas cargan cada vez que aparecen, pero con saberlo una vez basta. */
    void loadStatus() {
        if (!isAvailable() && !status.isRunning()) {
            status.run(api.aiStatus());
        }
    }

    boolean isAvailable() {
        return status.getValue() != null && status.getValue().isSuccess() && status.getValue().data().isAvailable();
    }
}
