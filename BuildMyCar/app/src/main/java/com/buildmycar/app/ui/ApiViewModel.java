package com.buildmycar.app.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import com.buildmycar.app.BuildMyCarApp;
import com.buildmycar.app.network.BuildMyCarApi;

public abstract class ApiViewModel extends AndroidViewModel {

    protected final BuildMyCarApi api;

    protected ApiViewModel(@NonNull Application application) {
        super(application);
        api = ((BuildMyCarApp) application).api();
    }
}
