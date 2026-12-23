package com.buildmycar.app.maintenance;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.MutableLiveData;

import com.buildmycar.app.ui.FormViewModel;

import java.time.LocalDate;

/** Lo elegido en los formularios de mantenimiento, que no se pierde al girar la pantalla. */
abstract class MaintenanceFormViewModel<T> extends FormViewModel<T> {

    final MutableLiveData<LocalDate> day = new MutableLiveData<>();
    @Nullable
    MaintenanceType type;

    MaintenanceFormViewModel(@NonNull Application application) {
        super(application);
    }
}
