package com.buildmycar.app.project;

import android.content.Intent;

import com.buildmycar.app.R;
import com.buildmycar.app.ai.SuggestionsActivity;
import com.buildmycar.app.ai.SummaryActivity;
import com.buildmycar.app.budget.BudgetActivity;
import com.buildmycar.app.modification.Modification;
import com.buildmycar.app.modification.ModificationFormActivity;
import com.buildmycar.app.part.CatalogActivity;
import com.buildmycar.app.photo.PhotosActivity;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.ListActivity;
import com.buildmycar.app.ui.Numbers;
import com.buildmycar.app.ui.Row;
import com.buildmycar.app.ui.Screens;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.math.BigDecimal;

/** Un proyecto con sus modificaciones. */
public class ProjectActivity extends ListActivity {

    public static final String EXTRA_ID = "id";

    private ProjectViewModel model;
    private long id;

    @Override
    protected void createScreen() {
        id = getIntent().getLongExtra(EXTRA_ID, 0);
        model = ApiViewModel.of(this, ProjectViewModel.class);
        createList(R.menu.project, R.string.add_modification);
        observe(model.project, this::load, this::showProject);
        observeList(model.modifications, R.string.modifications_empty, this::toRow);
        observeBudget(model.budget);
        observe(model.deleting, this::delete, nothing -> finish());
    }

    private void showProject(Project project) {
        setTitle(project.name());
        setCover(project.coverPhotoId());
    }

    private Row toRow(Modification modification) {
        String planned = getString(R.string.modification_planned,
                costs(modification.quantity(), modification.plannedCost(), modification.plannedTotal()));
        String costs = modification.actualCost() == null ? planned
                : planned + "\n" + getString(R.string.modification_actual,
                        costs(modification.quantity(), modification.actualCost(), modification.actualTotal()));
        String subtitle = getString(R.string.modification_subtitle,
                getString(modification.status().label), getString(modification.category().label));
        return new Row(modification.id(), modification.name(), subtitle, costs);
    }

    /** Con varias unidades muestra también el total, que es lo que suma en el presupuesto. */
    private String costs(int quantity, BigDecimal unitCost, BigDecimal total) {
        return quantity == 1 ? Numbers.formatCost(unitCost)
                : getString(R.string.modification_units, quantity, Numbers.formatCost(unitCost),
                        Numbers.formatCost(total));
    }

    @Override
    protected void load() {
        model.load(id);
    }

    @Override
    protected void openItem(long modificationId) {
        startActivity(new Intent(this, ModificationFormActivity.class)
                .putExtra(ModificationFormActivity.EXTRA_ID, modificationId));
    }

    @Override
    protected void openBudget() {
        startActivity(BudgetActivity.ofProject(this, id));
    }

    @Override
    protected void openPhotos() {
        startActivity(PhotosActivity.ofProject(this, id));
    }

    @Override
    protected void addItem() {
        String[] options = {getString(R.string.from_catalog), getString(R.string.by_hand),
                getString(R.string.ask_ai)};
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.add_modification)
                .setItems(options, (dialog, option) -> startActivity(switch (option) {
                    case 0 -> CatalogActivity.toAddTo(this, id);
                    case 1 -> new Intent(this, ModificationFormActivity.class)
                            .putExtra(ModificationFormActivity.EXTRA_PARENT_ID, id);
                    default -> SuggestionsActivity.of(this, id);
                }))
                .show();
    }

    @Override
    protected void onMenuItem(int itemId) {
        if (itemId == R.id.edit) {
            startActivity(new Intent(this, ProjectFormActivity.class).putExtra(ProjectFormActivity.EXTRA_ID, id));
        } else if (itemId == R.id.ai_summary) {
            startActivity(SummaryActivity.of(this, id));
        } else {
            Screens.confirmDelete(this, R.string.delete_project_title, R.string.delete_project_message, this::delete);
        }
    }

    private void delete() {
        model.delete(id);
    }
}
