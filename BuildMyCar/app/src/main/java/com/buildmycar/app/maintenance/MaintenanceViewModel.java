package com.buildmycar.app.maintenance;

import android.app.Application;

import androidx.annotation.NonNull;

import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.ui.ApiViewModel;

import java.util.List;

public class MaintenanceViewModel extends ApiViewModel {

    final ApiRequest<Maintenance> maintenance = new ApiRequest<>();
    /** Los de todos los coches, para las notificaciones. */
    final ApiRequest<List<CarReminder>> reminders = new ApiRequest<>();

    /** El permiso se pide solo una vez por visita, aunque se gire la pantalla. */
    boolean permissionAsked;

    public MaintenanceViewModel(@NonNull Application application) {
        super(application);
    }

    void load(long carId) {
        maintenance.run(api.maintenance(carId));
        reminders.run(api.reminders());
    }
}
