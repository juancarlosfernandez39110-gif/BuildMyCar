package com.buildmycar.app.maintenance;

import android.app.Application;

import androidx.annotation.NonNull;

import retrofit2.Call;

public class ReminderFormViewModel extends MaintenanceFormViewModel<Reminder> {

    public ReminderFormViewModel(@NonNull Application application) {
        super(application);
    }

    void delete(long id) {
        deleting.run(api.deleteReminder(id));
    }

    @Override
    protected Call<Reminder> loadCall(long id) {
        return api.reminder(id);
    }

    @Override
    protected Call<Reminder> createCall(long carId, Reminder reminder) {
        return api.createReminder(carId, reminder);
    }

    @Override
    protected Call<Reminder> updateCall(long id, Reminder reminder) {
        return api.updateReminder(id, reminder);
    }
}
