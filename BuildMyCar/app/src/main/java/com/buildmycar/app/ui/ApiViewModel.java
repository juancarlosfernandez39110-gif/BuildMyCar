package com.buildmycar.app.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.buildmycar.app.BuildMyCarApp;
import com.buildmycar.app.network.BuildMyCarApi;

public abstract class ApiViewModel extends AndroidViewModel {

    protected final BuildMyCarApi api;

    protected ApiViewModel(@NonNull Application application) {
        super(application);
        api = ((BuildMyCarApp) application).api();
    }

    /** Usa la aplicación de la pantalla y no la que Android guarda en estático, para que las pruebas no se mezclen. */
    public static <T extends ApiViewModel> T of(AppCompatActivity screen, Class<T> type) {
        return new ViewModelProvider(screen,
                new ViewModelProvider.AndroidViewModelFactory(screen.getApplication())).get(type);
    }
}
