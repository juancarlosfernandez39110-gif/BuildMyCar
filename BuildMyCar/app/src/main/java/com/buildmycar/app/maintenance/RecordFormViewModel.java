package com.buildmycar.app.maintenance;

import android.app.Application;

import androidx.annotation.NonNull;

import java.time.LocalDate;

import retrofit2.Call;

public class RecordFormViewModel extends MaintenanceFormViewModel<MaintenanceRecord> {

    /** Marca un aviso como hecho, en vez de apuntar algo suelto en un coche. */
    boolean ofReminder;

    public RecordFormViewModel(@NonNull Application application) {
        super(application);
        day.setValue(LocalDate.now());
    }

    void delete(long id) {
        deleting.run(api.deleteRecord(id));
    }

    @Override
    protected Call<MaintenanceRecord> loadCall(long id) {
        return api.record(id);
    }

    @Override
    protected Call<MaintenanceRecord> createCall(long parentId, MaintenanceRecord item) {
        return ofReminder ? api.markDone(parentId, item) : api.createRecord(parentId, item);
    }

    @Override
    protected Call<MaintenanceRecord> updateCall(long id, MaintenanceRecord item) {
        return api.updateRecord(id, item);
    }
}
