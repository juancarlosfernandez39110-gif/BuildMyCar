package com.buildmycar.app.garage;

import android.content.Intent;

import com.buildmycar.app.R;
import com.buildmycar.app.homologation.HomologationActivity;
import com.buildmycar.app.maintenance.CarReminder;
import com.buildmycar.app.maintenance.MaintenanceActivity;
import com.buildmycar.app.maintenance.MaintenanceNotices;
import com.buildmycar.app.maintenance.MaintenanceTexts;
import com.buildmycar.app.maintenance.Reminder;
import com.buildmycar.app.maintenance.ReminderStatus;
import com.buildmycar.app.part.CatalogActivity;
import com.buildmycar.app.part.WishlistActivity;
import com.buildmycar.app.social.ExploreActivity;
import com.buildmycar.app.social.OwnProfileActivity;
import com.buildmycar.app.subscription.SubscriptionActivity;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.ListActivity;
import com.buildmycar.app.ui.Row;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/** Pantalla inicial: los coches del usuario. */
public class GarageActivity extends ListActivity {

    private GarageViewModel model;
    private List<CarReminder> pending = List.of();

    @Override
    protected void createScreen() {
        model = ApiViewModel.of(this, GarageViewModel.class);
        createList(R.menu.garage, R.string.add_car);
        hideBackButton();
        setTitle(getString(R.string.garage));
        observeList(model.cars, R.string.garage_empty, car -> new Row(car.id(),
                getString(R.string.car_title, car.brand(), car.model()),
                getString(R.string.car_subtitle, car.year(), car.engine()), car.licensePlate(),
                new Row.Cover(car.coverPhotoId(), true)));
        observe(model.reminders, this::load, this::showReminders);
        observe(model.logout, model::logout, nothing -> closeSession(false));
    }

    /** Encima de los coches, solo lo que toca pronto o ya se ha pasado. */
    private void showReminders(List<CarReminder> reminders) {
        new MaintenanceNotices(this).update(reminders);
        LocalDate today = LocalDate.now();
        pending = reminders.stream()
                .filter(item -> item.reminder().statusOn(today) != ReminderStatus.OK)
                .collect(Collectors.toList());
        showAbove(pending.stream().map(item -> {
            Reminder reminder = item.reminder();
            return new Row(reminder.id(), getString(R.string.reminder_of_car, MaintenanceTexts.title(this, reminder),
                    getString(R.string.car_title, item.brand(), item.model())),
                    MaintenanceTexts.due(this, reminder, today), null, R.drawable.ic_category_other);
        }).collect(Collectors.toList()));
    }

    @Override
    protected void openShortcut(long id) {
        pending.stream().filter(item -> item.reminder().id() == id).findFirst()
                .ifPresent(item -> startActivity(MaintenanceActivity.of(this, item.reminder().carId())));
    }

    @Override
    protected void load() {
        model.load();
    }

    @Override
    protected void openItem(long id) {
        startActivity(new Intent(this, CarActivity.class).putExtra(CarActivity.EXTRA_ID, id));
    }

    @Override
    protected void addItem() {
        startActivity(new Intent(this, CarFormActivity.class));
    }

    @Override
    protected void onMenuItem(int itemId) {
        if (itemId == R.id.catalog) {
            startActivity(new Intent(this, CatalogActivity.class));
        } else if (itemId == R.id.homologation) {
            startActivity(HomologationActivity.guide(this));
        } else if (itemId == R.id.wishlist) {
            startActivity(new Intent(this, WishlistActivity.class));
        } else if (itemId == R.id.explore) {
            startActivity(new Intent(this, ExploreActivity.class));
        } else if (itemId == R.id.own_profile) {
            startActivity(new Intent(this, OwnProfileActivity.class));
        } else if (itemId == R.id.subscription) {
            startActivity(new Intent(this, SubscriptionActivity.class));
        } else {
            model.logout();
        }
    }
}
