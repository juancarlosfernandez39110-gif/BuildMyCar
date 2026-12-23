package com.buildmycar.app.social;

import android.app.Application;

import androidx.annotation.NonNull;

import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.ui.ApiViewModel;

public class QrViewModel extends ApiViewModel {

    final ApiRequest<Build> build = new ApiRequest<>();
    final ApiRequest<Qr> qr = new ApiRequest<>();
    final ApiRequest<Void> cancelling = new ApiRequest<>();

    public QrViewModel(@NonNull Application application) {
        super(application);
    }

    void load(long id) {
        build.run(api.build(id));
        qr.run(api.qr(id));
    }

    void create(long id) {
        qr.run(api.createQr(id));
    }

    void cancel(long id) {
        cancelling.run(api.deleteQr(id));
    }
}
