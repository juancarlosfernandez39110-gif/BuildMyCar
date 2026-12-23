package com.buildmycar.app.maintenance;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.os.Looper;

import com.buildmycar.app.TestApp;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.TimeUnit;

import mockwebserver3.MockResponse;

@RunWith(RobolectricTestRunner.class)
public class MaintenanceNoticesTest {

    private static final LocalDate DUE = LocalDate.of(2027, 3, 31);
    private static final LocalDate NOTICE = DUE.minusDays(30);

    private TestApp app;
    private NotificationManager notifications;
    private MaintenanceNotices notices;

    @Before
    public void prepare() {
        app = (TestApp) RuntimeEnvironment.getApplication();
        app.session().open("token-1");
        notifications = app.getSystemService(NotificationManager.class);
        shadowOf(notifications).setNotificationsEnabled(true);
        notices = new MaintenanceNotices(app);
    }

    @After
    public void closeServer() {
        app.server.close();
    }

    @Test
    public void eachReminderIsShownOnceWhenItIsNearAndOnceWhenItIsOverdue() {
        notices.update(List.of(itv(DUE)));

        notices.show(NOTICE.minusDays(1));
        assertEquals(0, shown());
        notices.show(NOTICE);
        assertEquals("ITV · SEAT Ibiza", latest().extras.getString(Notification.EXTRA_TITLE));
        assertEquals("Pronto · Toca el 31 de marzo de 2027", latest().extras.getString(Notification.EXTRA_TEXT));

        notifications.cancelAll();
        notices.show(NOTICE.plusDays(1));
        notices.show(DUE);
        assertEquals("No se repite cada día", 0, shown());
        notices.show(DUE.plusDays(1));
        assertEquals("Ya toca · Venció el 31 de marzo de 2027", latest().extras.getString(Notification.EXTRA_TEXT));
    }

    @Test
    public void theNextTimeItIsShownAgain() {
        notices.update(List.of(itv(DUE)));
        notices.show(NOTICE);
        notifications.cancelAll();

        notices.update(List.of(itv(DUE.plusYears(1))));
        notices.show(NOTICE.plusDays(1));
        assertEquals(0, shown());
        notices.show(DUE.plusYears(1));
        assertEquals(1, shown());
    }

    @Test
    public void withoutPermissionItWaitsUntilItIsGiven() {
        shadowOf(notifications).setNotificationsEnabled(false);
        notices.update(List.of(itv(DUE)));
        notices.show(DUE);
        assertEquals(0, shown());

        shadowOf(notifications).setNotificationsEnabled(true);
        notices.show(DUE);
        assertEquals(1, shown());
    }

    @Test
    public void itIsCheckedDailyUntilTheSessionIsClosed() {
        notices.update(List.of(itv(DUE)));
        JobInfo job = app.getSystemService(JobScheduler.class).getPendingJob(MaintenanceNotices.JOB);
        assertTrue(job.isPeriodic());
        assertTrue(job.isPersisted());
        assertEquals(TimeUnit.DAYS.toMillis(1), job.getIntervalMillis());
        notices.show(DUE);

        notices.stop();

        assertNull(app.getSystemService(JobScheduler.class).getPendingJob(MaintenanceNotices.JOB));
        assertEquals(0, shown());
        notices.show(DUE);
        assertEquals("No queda ningún aviso guardado", 0, shown());
    }

    @Test
    public void theDailyCheckUsesTheSavedRemindersIfTheServerFails() throws Exception {
        notices.update(List.of(itv(LocalDate.now().minusDays(1))));
        app.server.enqueue(new MockResponse.Builder().code(401).build());

        MaintenanceCheckService service = Robolectric.setupService(MaintenanceCheckService.class);
        assertTrue(service.onStartJob(null));

        assertNotNull(app.server.takeRequest(5, TimeUnit.SECONDS));
        for (int i = 0; i < 100 && shown() == 0; i++) {
            Thread.sleep(20);
            shadowOf(Looper.getMainLooper()).idle();
        }
        assertEquals(1, shown());
    }

    private int shown() {
        return shadowOf(notifications).size();
    }

    private Notification latest() {
        return shadowOf(notifications).getAllNotifications().get(0);
    }

    private static CarReminder itv(LocalDate due) {
        return new CarReminder("SEAT", "Ibiza", new Reminder(5L, 7L, MaintenanceType.ITV, null, due.toString(), null,
                12, null, ReminderStatus.OK, due.minusDays(30).toString(), null));
    }
}
