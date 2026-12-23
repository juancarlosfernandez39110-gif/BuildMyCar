package com.buildmycar.app.auth;

import android.app.Application;

import androidx.annotation.NonNull;

import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.ui.ApiViewModel;

public class AuthViewModel extends ApiViewModel {

    final ApiRequest<Void> registration = new ApiRequest<>();
    final ApiRequest<Session> login = new ApiRequest<>();

    boolean registering;
    private Credentials credentials;

    public AuthViewModel(@NonNull Application application) {
        super(application);
    }

    void submit(String email, String password) {
        credentials = new Credentials(email, password);
        if (registering) {
            registration.run(api.register(credentials));
        } else {
            login.run(api.login(credentials));
        }
    }

    /** Tras crear la cuenta entra con los mismos datos, sin volver a pedirlos. */
    void loginAfterRegistration() {
        if (registering) {
            registering = false;
            login.run(api.login(credentials));
        }
    }
}
