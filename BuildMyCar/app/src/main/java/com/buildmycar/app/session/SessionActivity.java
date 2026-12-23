package com.buildmycar.app.session;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.buildmycar.app.BuildMyCarApp;
import com.buildmycar.app.auth.AuthActivity;
import com.buildmycar.app.maintenance.MaintenanceNotices;
import com.buildmycar.app.network.ApiError;

/** Pantalla que exige haber iniciado sesión. */
public abstract class SessionActivity extends AppCompatActivity {

    @Override
    protected final void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (((BuildMyCarApp) getApplication()).session().isOpen()) {
            createScreen();
        } else {
            openLogin(false);
        }
    }

    /** Sustituye a onCreate: solo se llama con la sesión iniciada. */
    protected abstract void createScreen();

    /** Si el servidor ya no acepta la sesión, vuelve al inicio de sesión y devuelve true. */
    protected final boolean closedByServer(ApiError error) {
        if (!error.isUnauthorized()) {
            return false;
        }
        closeSession(true);
        return true;
    }

    protected final void closeSession(boolean expired) {
        BuildMyCarApp app = (BuildMyCarApp) getApplication();
        app.session().close();
        app.photos().clear(app);
        new MaintenanceNotices(app).stop();
        openLogin(expired);
    }

    private void openLogin(boolean expired) {
        startActivity(new Intent(this, AuthActivity.class)
                .putExtra(AuthActivity.EXTRA_EXPIRED, expired)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        finish();
    }
}
