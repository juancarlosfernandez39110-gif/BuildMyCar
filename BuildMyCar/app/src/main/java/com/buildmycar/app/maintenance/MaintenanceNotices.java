package com.buildmycar.app.maintenance;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TaskStackBuilder;
import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import androidx.core.app.NotificationCompat;

import com.buildmycar.app.R;
import com.buildmycar.app.garage.GarageActivity;
import com.google.gson.Gson;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Notificaciones del propio móvil. Guarda una copia de los avisos para que salgan aunque el servidor no responda,
 * y enseña cada uno una vez cuando se acerca y otra cuando se pasa.
 */
public final class MaintenanceNotices {

    static final int JOB = 1;

    private static final String CHANNEL = "maintenance";
    private static final String REMINDERS = "reminders";
    private static final String SHOWN = "shown";

    private final Context context;
    private final SharedPreferences saved;
    private final NotificationManager notifications;
    private final JobScheduler jobs;

    public MaintenanceNotices(Context context) {
        this.context = context.getApplicationContext();
        saved = context.getSharedPreferences("maintenance", Context.MODE_PRIVATE);
        notifications = context.getSystemService(NotificationManager.class);
        jobs = context.getSystemService(JobScheduler.class);
    }

    /** Guarda los avisos de todos los coches y se asegura de que se revisen cada día. */
    public void update(List<CarReminder> reminders) {
        saved.edit().putString(REMINDERS, new Gson().toJson(reminders)).apply();
        if (jobs.getPendingJob(JOB) == null) {
            jobs.schedule(new JobInfo.Builder(JOB, new ComponentName(context, MaintenanceCheckService.class))
                    .setPeriodic(TimeUnit.DAYS.toMillis(1))
                    .setPersisted(true)
                    .build());
        }
    }

    /** Al cerrar la sesión no queda nada de la cuenta en el móvil. */
    public void stop() {
        jobs.cancel(JOB);
        notifications.cancelAll();
        saved.edit().clear().apply();
    }

    boolean areAllowed() {
        return notifications.areNotificationsEnabled();
    }

    void show(LocalDate today) {
        if (!areAllowed()) {
            // Sin darlos por enseñados: saldrán cuando el usuario active las notificaciones.
            return;
        }
        notifications.createNotificationChannel(new NotificationChannel(CHANNEL,
                context.getString(R.string.maintenance), NotificationManager.IMPORTANCE_DEFAULT));
        Set<String> before = saved.getStringSet(SHOWN, Set.of());
        Set<String> shown = new HashSet<>();
        for (CarReminder item : new Gson().fromJson(saved.getString(REMINDERS, "[]"), CarReminder[].class)) {
            Reminder reminder = item.reminder();
            ReminderStatus status = reminder.statusOn(today);
            if (status == ReminderStatus.OK) {
                continue;
            }
            // Con la fecha y los kilómetros, la próxima vez que toque lo mismo vuelve a avisar.
            String key = reminder.id() + " " + status + " " + reminder.dueOn() + " " + reminder.dueKm();
            shown.add(key);
            if (!before.contains(key)) {
                notifications.notify(reminder.id().intValue(), notification(item, today));
            }
        }
        saved.edit().putStringSet(SHOWN, shown).apply();
    }

    private Notification notification(CarReminder item, LocalDate today) {
        Reminder reminder = item.reminder();
        String text = MaintenanceTexts.due(context, reminder, today);
        PendingIntent open = TaskStackBuilder.create(context)
                .addNextIntent(new Intent(context, GarageActivity.class))
                .addNextIntent(MaintenanceActivity.of(context, reminder.carId()))
                .getPendingIntent(reminder.id().intValue(),
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        return new NotificationCompat.Builder(context, CHANNEL)
                .setSmallIcon(R.drawable.ic_category_other)
                .setColor(context.getColor(R.color.accent))
                .setContentTitle(context.getString(R.string.reminder_of_car,
                        MaintenanceTexts.title(context, reminder),
                        context.getString(R.string.car_title, item.brand(), item.model())))
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setContentIntent(open)
                .setAutoCancel(true)
                .build();
    }
}
