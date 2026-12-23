package com.buildmycar.app.maintenance;

import android.app.job.JobParameters;
import android.app.job.JobService;

import androidx.annotation.NonNull;

import com.buildmycar.app.BuildMyCarApp;

import java.time.LocalDate;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Revisión diaria, aunque la app esté cerrada: pide los avisos al servidor y, si no contesta, usa los guardados. */
public class MaintenanceCheckService extends JobService {

    private Call<List<CarReminder>> call;

    @Override
    public boolean onStartJob(JobParameters job) {
        BuildMyCarApp app = (BuildMyCarApp) getApplication();
        String token = app.session().token();
        if (token == null) {
            return false;
        }
        MaintenanceNotices notices = new MaintenanceNotices(this);
        call = app.api().reminders();
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<List<CarReminder>> call,
                    @NonNull Response<List<CarReminder>> response) {
                finish(response.body());
            }

            @Override
            public void onFailure(@NonNull Call<List<CarReminder>> call, @NonNull Throwable failure) {
                if (!call.isCanceled()) {
                    finish(null);
                }
            }

            private void finish(List<CarReminder> reminders) {
                // Si mientras tanto se ha cerrado la sesión, no se guarda ni se enseña nada.
                if (token.equals(app.session().token())) {
                    if (reminders != null) {
                        notices.update(reminders);
                    }
                    notices.show(LocalDate.now());
                }
                jobFinished(job, false);
            }
        });
        return true;
    }

    /** Android corta la revisión, por ejemplo, para ahorrar batería. Devuelve true para repetirla. */
    @Override
    public boolean onStopJob(JobParameters job) {
        if (call != null) {
            call.cancel();
        }
        return true;
    }
}
