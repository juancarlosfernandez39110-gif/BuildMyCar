package com.buildmycar.app.maintenance;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.recyclerview.widget.ConcatAdapter;

import com.buildmycar.app.R;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.Dates;
import com.buildmycar.app.ui.FormActivity;
import com.buildmycar.app.ui.LoadingActivity;
import com.buildmycar.app.ui.Numbers;
import com.buildmycar.app.ui.Row;
import com.buildmycar.app.ui.RowAdapter;
import com.buildmycar.app.ui.TextAdapter;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/** Avisos, historial, kilómetros y gasto de mantenimiento de un coche. */
public class MaintenanceActivity extends LoadingActivity {

    private static final String EXTRA_CAR_ID = "carId";

    private final ActivityResultLauncher<String> permission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), allowed -> showNoticesRow());
    private final TextAdapter spending = new TextAdapter();
    private final RowAdapter mileage = new RowAdapter(row -> openForm(MileageFormActivity.class, carId()));
    private final RowAdapter allowNotices = new RowAdapter(row -> openNotificationSettings());
    private final TextAdapter remindersTitle = new TextAdapter();
    private final RowAdapter reminders = new RowAdapter(this::chooseAction);
    private final TextAdapter recordsTitle = new TextAdapter();
    private final RowAdapter records = new RowAdapter(id -> openForm(RecordFormActivity.class, id));

    private MaintenanceViewModel model;
    private MaintenanceNotices notices;
    private List<Reminder> shown = List.of();

    public static Intent of(Context context, long carId) {
        return new Intent(context, MaintenanceActivity.class).putExtra(EXTRA_CAR_ID, carId);
    }

    @Override
    protected void createScreen() {
        model = ApiViewModel.of(this, MaintenanceViewModel.class);
        notices = new MaintenanceNotices(this);
        createContent(new ConcatAdapter(spending, mileage, allowNotices, remindersTitle, reminders, recordsTitle,
                records));
        createMenu(R.menu.maintenance);
        setTitle(getString(R.string.maintenance));
        showAddButton(R.string.add_reminder, () -> startActivity(
                new Intent(this, ReminderFormActivity.class).putExtra(FormActivity.EXTRA_PARENT_ID, carId())));
        observe(model.maintenance, this::load, this::showMaintenance);
        observe(model.reminders, this::load, notices::update);
    }

    @Override
    protected void load() {
        model.load(carId());
    }

    @Override
    protected void onMenuItem(int itemId) {
        startActivity(RecordFormActivity.ofCar(this, carId()));
    }

    private void showMaintenance(Maintenance maintenance) {
        shown = maintenance.reminders();
        LocalDate today = LocalDate.now();
        Maintenance.Spending spent = maintenance.spending();
        spending.setText(getString(R.string.maintenance_spending, Numbers.formatCost(spent.maintenance()),
                Numbers.formatCost(spent.modifications()), Numbers.formatCost(spent.total())));
        mileage.submitList(List.of(mileageRow(maintenance.mileage())));
        remindersTitle.setText(getString(shown.isEmpty() ? R.string.reminders_empty : R.string.reminders));
        reminders.submitList(shown.stream()
                .map(reminder -> new Row(reminder.id(), MaintenanceTexts.title(this, reminder),
                        MaintenanceTexts.due(this, reminder, today), MaintenanceTexts.repeat(this, reminder)))
                .collect(Collectors.toList()));
        recordsTitle.setText(getString(
                maintenance.records().isEmpty() ? R.string.records_empty : R.string.records));
        records.submitList(maintenance.records().stream()
                .map(record -> new Row(record.id(), MaintenanceTexts.title(this, record.type(), record.name()),
                        MaintenanceTexts.record(this, record), Numbers.formatCost(record.cost())))
                .collect(Collectors.toList()));
        askForPermission();
        showNoticesRow();
    }

    private Row mileageRow(Mileage current) {
        return current.km() == null
                ? new Row(0, getString(R.string.mileage_missing), getString(R.string.mileage_missing_help), null)
                : new Row(0, MaintenanceTexts.km(this, current.km()), getString(R.string.mileage_updated,
                        Dates.format(LocalDate.parse(current.updatedOn()))), null);
    }

    /** Se pide cuando ya hay algo de lo que avisar, para que se entienda el motivo. */
    private void askForPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !shown.isEmpty() && !notices.areAllowed()
                && !model.permissionAsked) {
            model.permissionAsked = true;
            permission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    private void showNoticesRow() {
        allowNotices.submitList(shown.isEmpty() || notices.areAllowed() ? List.of()
                : List.of(new Row(0, getString(R.string.notices_off), getString(R.string.notices_off_help), null)));
    }

    private void openNotificationSettings() {
        startActivity(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName()));
    }

    private void chooseAction(long id) {
        shown.stream().filter(reminder -> reminder.id() == id).findFirst().ifPresent(reminder -> {
            String title = MaintenanceTexts.title(this, reminder);
            new MaterialAlertDialogBuilder(this)
                    .setTitle(title)
                    .setItems(new String[] {getString(R.string.reminder_done), getString(R.string.edit)},
                            (dialog, option) -> {
                                if (option == 0) {
                                    startActivity(RecordFormActivity.ofReminder(this, id, title));
                                } else {
                                    openForm(ReminderFormActivity.class, id);
                                }
                            })
                    .show();
        });
    }

    private void openForm(Class<? extends FormActivity<?>> form, long id) {
        startActivity(new Intent(this, form).putExtra(FormActivity.EXTRA_ID, id));
    }

    private long carId() {
        return getIntent().getLongExtra(EXTRA_CAR_ID, 0);
    }
}
