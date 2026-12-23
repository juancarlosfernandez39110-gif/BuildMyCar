package com.buildmycar.app.part;

import android.content.Intent;

import com.buildmycar.app.R;
import com.buildmycar.app.project.ProjectActivity;
import com.buildmycar.app.project.ProjectOption;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.ListActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;
import java.util.stream.Collectors;

/** Piezas que el usuario quiere, hasta que las pasa a un proyecto o las quita. */
public class WishlistActivity extends ListActivity {

    private WishlistViewModel model;
    private List<Part> wishes = List.of();

    @Override
    protected void createScreen() {
        model = ApiViewModel.of(this, WishlistViewModel.class);
        createList(R.string.find_parts);
        setTitle(getString(R.string.wishlist));
        setHeader(getString(R.string.wishlist_help));
        observe(model.wishes, this::load, this::showWishes);
        observe(model.projects, model::loadProjects, this::chooseProject);
        observe(model.moving, model::retryMove, modification -> openProject());
        observe(model.removing, model::retryRemove, nothing -> load());
    }

    @Override
    protected void load() {
        model.load();
    }

    private void showWishes(List<Part> parts) {
        wishes = parts;
        showRows(parts.stream().map(part -> CatalogActivity.toRow(this, part)).collect(Collectors.toList()),
                parts.isEmpty() ? getString(R.string.wishlist_empty) : null, false);
    }

    @Override
    protected void openItem(long id) {
        wishes.stream().filter(part -> part.id() == id).findFirst().ifPresent(this::showWish);
    }

    private void showWish(Part part) {
        MaterialAlertDialogBuilder dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(part.fullName())
                .setMessage(CatalogActivity.describe(this, part))
                .setPositiveButton(R.string.move_wish, (view, which) -> model.chooseProject(part.id()))
                .setNegativeButton(R.string.remove_wish, (view, which) -> model.remove(part.id()));
        if (part.url() != null) {
            dialog.setNeutralButton(R.string.open_link,
                    (view, which) -> CatalogActivity.openLink(this, part.url()));
        }
        dialog.show();
    }

    private void chooseProject(List<ProjectOption> projects) {
        if (!model.choosingProject) {
            return;
        }
        model.choosingProject = false;
        if (projects.isEmpty()) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.no_projects_title)
                    .setMessage(R.string.no_projects_message)
                    .setNegativeButton(R.string.close, null)
                    .show();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.move_wish)
                .setItems(projects.stream().map(project -> project.label(this)).toArray(String[]::new),
                        (dialog, option) -> model.moveTo(projects.get(option).id()))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void openProject() {
        if (model.openingProject) {
            model.openingProject = false;
            startActivity(new Intent(this, ProjectActivity.class)
                    .putExtra(ProjectActivity.EXTRA_ID, model.projectId));
        }
    }

    @Override
    protected void addItem() {
        startActivity(new Intent(this, CatalogActivity.class));
    }
}
