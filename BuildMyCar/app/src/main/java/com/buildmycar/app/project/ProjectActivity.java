package com.buildmycar.app.project;

import android.content.Intent;

import com.buildmycar.app.R;
import com.buildmycar.app.ai.SuggestionsActivity;
import com.buildmycar.app.ai.SummaryActivity;
import com.buildmycar.app.budget.BudgetActivity;
import com.buildmycar.app.homologation.HomologationActivity;
import com.buildmycar.app.modification.CostText;
import com.buildmycar.app.modification.Modification;
import com.buildmycar.app.modification.ModificationFormActivity;
import com.buildmycar.app.part.CatalogActivity;
import com.buildmycar.app.photo.PhotosActivity;
import com.buildmycar.app.social.SharingFormActivity;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.ListActivity;
import com.buildmycar.app.ui.Row;
import com.buildmycar.app.ui.Screens;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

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
        String costs = CostText.of(this, modification.quantity(), modification.plannedCost(),
                modification.plannedTotal(), modification.actualCost(), modification.actualTotal());
        String subtitle = getString(R.string.modification_subtitle,
                getString(modification.status().label), getString(modification.category().label));
        return new Row(modification.id(), modification.name(), subtitle, costs, modification.category().icon);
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
        } else if (itemId == R.id.share) {
            startActivity(new Intent(this, SharingFormActivity.class).putExtra(SharingFormActivity.EXTRA_ID, id));
        } else if (itemId == R.id.ai_summary) {
            startActivity(SummaryActivity.of(this, id));
        } else if (itemId == R.id.homologation) {
            startActivity(HomologationActivity.ofProject(this, id));
        } else {
            Screens.confirmDelete(this, R.string.delete_project_title, R.string.delete_project_message, this::delete);
        }
    }

    private void delete() {
        model.delete(id);
    }
}
