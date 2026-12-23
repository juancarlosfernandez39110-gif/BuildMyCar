package com.buildmycar.app.garage;

import android.content.Intent;

import com.buildmycar.app.R;
import com.buildmycar.app.budget.BudgetActivity;
import com.buildmycar.app.car3d.Car3dActivity;
import com.buildmycar.app.maintenance.Maintenance;
import com.buildmycar.app.maintenance.MaintenanceActivity;
import com.buildmycar.app.maintenance.MaintenanceTexts;
import com.buildmycar.app.maintenance.Reminder;
import com.buildmycar.app.photo.PhotosActivity;
import com.buildmycar.app.power.PowerActivity;
import com.buildmycar.app.project.ProjectActivity;
import com.buildmycar.app.project.ProjectFormActivity;
import com.buildmycar.app.social.SimilarBuildsSection;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.ListActivity;
import com.buildmycar.app.ui.Numbers;
import com.buildmycar.app.ui.Row;
import com.buildmycar.app.ui.Screens;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Ficha de un coche con sus proyectos. */
public class CarActivity extends ListActivity {

    public static final String EXTRA_ID = "id";

    private CarViewModel model;
    private SimilarBuildsSection similarBuilds;
    private long id;

    @Override
    protected void createScreen() {
        id = getIntent().getLongExtra(EXTRA_ID, 0);
        model = ApiViewModel.of(this, CarViewModel.class);
        createList(R.menu.car, R.string.add_project);
        similarBuilds = new SimilarBuildsSection(this);
        addBelow(similarBuilds.adapter());
        observe(model.car, this::load, this::showCar);
        observeList(model.projects, R.string.projects_empty,
                project -> new Row(project.id(), project.name(), null, null,
                        new Row.Cover(project.coverPhotoId(), false)));
        observeBudget(model.budget);
        observe(model.maintenance, this::load, this::showMaintenance);
        observe(model.deleting, this::delete, nothing -> finish());
    }

    private void showCar(Car car) {
        show3dButton(() -> startActivity(Car3dActivity.of(this, id, car)));
        similarBuilds.setCar(car);
        setCover(car.coverPhotoId());
        setTitle(getString(R.string.car_title, car.brand(), car.model()));
        setHeader(Stream.of(getString(R.string.car_subtitle, car.year(), car.engine()), car.licensePlate(), car.notes())
                .filter(Objects::nonNull)
                .collect(Collectors.joining("\n")));
    }

    /** Lo próximo que toca y lo gastado; abre el mantenimiento. */
    private void showMaintenance(Maintenance maintenance) {
        Reminder next = maintenance.reminders().isEmpty() ? null : maintenance.reminders().get(0);
        String subtitle = next == null ? getString(R.string.maintenance_nothing)
                : getString(R.string.maintenance_next, MaintenanceTexts.title(this, next),
                        MaintenanceTexts.due(this, next, LocalDate.now()));
        String spent = maintenance.spending().maintenance().signum() == 0 ? null
                : getString(R.string.maintenance_spent, Numbers.formatCost(maintenance.spending().maintenance()));
        showBelow(List.of(new Row(id, getString(R.string.maintenance), subtitle, spent,
                R.drawable.ic_category_other)));
    }

    @Override
    protected void openShortcut(long carId) {
        startActivity(MaintenanceActivity.of(this, carId));
    }

    @Override
    protected void load() {
        model.load(id);
        similarBuilds.load(id);
    }

    @Override
    protected void openItem(long projectId) {
        startActivity(new Intent(this, ProjectActivity.class).putExtra(ProjectActivity.EXTRA_ID, projectId));
    }

    @Override
    protected void openBudget() {
        startActivity(BudgetActivity.ofCar(this, id));
    }

    @Override
    protected void openPhotos() {
        startActivity(PhotosActivity.ofCar(this, id));
    }

    @Override
    protected void addItem() {
        startActivity(new Intent(this, ProjectFormActivity.class).putExtra(ProjectFormActivity.EXTRA_PARENT_ID, id));
    }

    @Override
    protected void onMenuItem(int itemId) {
        if (itemId == R.id.edit) {
            startActivity(new Intent(this, CarFormActivity.class).putExtra(CarFormActivity.EXTRA_ID, id));
        } else if (itemId == R.id.power) {
            startActivity(PowerActivity.ofCar(this, id));
        } else {
            Screens.confirmDelete(this, R.string.delete_car_title, R.string.delete_car_message, this::delete);
        }
    }

    private void delete() {
        model.delete(id);
    }
}
