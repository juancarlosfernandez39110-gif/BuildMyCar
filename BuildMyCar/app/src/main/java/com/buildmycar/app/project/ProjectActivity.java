package com.buildmycar.app.project;

import android.content.Intent;

import androidx.lifecycle.ViewModelProvider;

import com.buildmycar.app.R;
import com.buildmycar.app.modification.Modification;
import com.buildmycar.app.modification.ModificationFormActivity;
import com.buildmycar.app.ui.ListActivity;
import com.buildmycar.app.ui.Numbers;
import com.buildmycar.app.ui.Row;
import com.buildmycar.app.ui.Screens;

/** Un proyecto con sus modificaciones. */
public class ProjectActivity extends ListActivity {

    public static final String EXTRA_ID = "id";

    private ProjectViewModel model;
    private long id;

    @Override
    protected void createScreen() {
        id = getIntent().getLongExtra(EXTRA_ID, 0);
        model = new ViewModelProvider(this).get(ProjectViewModel.class);
        createList(R.menu.project, R.string.add_modification);
        showBackButton();
        observe(model.project, this::load, project -> setTitle(project.name()));
        observeList(model.modifications, R.string.modifications_empty, this::toRow);
        observe(model.deleting, this::delete, nothing -> finish());
    }

    private Row toRow(Modification modification) {
        String planned = Numbers.formatCost(modification.plannedCost());
        String costs = modification.actualCost() == null
                ? getString(R.string.modification_planned, modification.quantity(), planned)
                : getString(R.string.modification_planned_and_actual, modification.quantity(), planned,
                        Numbers.formatCost(modification.actualCost()));
        String subtitle = getString(R.string.modification_subtitle,
                getString(modification.status().label), getString(modification.category().label));
        return new Row(modification.id(), modification.name(), subtitle, costs);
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
    protected void addItem() {
        startActivity(new Intent(this, ModificationFormActivity.class)
                .putExtra(ModificationFormActivity.EXTRA_PARENT_ID, id));
    }

    @Override
    protected void onMenuItem(int itemId) {
        if (itemId == R.id.edit) {
            startActivity(new Intent(this, ProjectFormActivity.class).putExtra(ProjectFormActivity.EXTRA_ID, id));
        } else {
            Screens.confirmDelete(this, R.string.delete_project_title, R.string.delete_project_message, this::delete);
        }
    }

    private void delete() {
        model.delete(id);
    }
}
