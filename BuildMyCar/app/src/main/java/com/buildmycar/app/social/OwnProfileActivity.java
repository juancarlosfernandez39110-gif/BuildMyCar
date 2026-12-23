package com.buildmycar.app.social;

import android.content.Intent;

import androidx.annotation.Nullable;

import com.buildmycar.app.R;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.LoadingActivity;
import com.buildmycar.app.ui.Screens;
import com.buildmycar.app.ui.TextAdapter;

/** Perfil público propio: crearlo, editarlo o borrarlo. Un moderador llega desde aquí a las denuncias. */
public class OwnProfileActivity extends LoadingActivity {

    private final TextAdapter content = new TextAdapter();
    private OwnProfileViewModel model;
    @Nullable
    private OwnProfile profile;

    @Override
    protected void createScreen() {
        model = ApiViewModel.of(this, OwnProfileViewModel.class);
        createContent(content);
        createMenu(R.menu.own_profile);
        setTitle(getString(R.string.own_profile));
        observe(model.status, this::load, this::showStatus);
        observe(model.deleting, model::delete, nothing -> load());
    }

    @Override
    protected void load() {
        model.load();
    }

    @Override
    protected void onMenuItem(int itemId) {
        if (itemId == R.id.view_as_others) {
            startActivity(ProfileActivity.of(this, profile.username()));
        } else if (itemId == R.id.reports) {
            startActivity(new Intent(this, ModerationActivity.class));
        } else {
            Screens.confirmDelete(this, R.string.delete_profile_title, R.string.delete_profile_message,
                    model::delete);
        }
    }

    private void showStatus(OwnProfileStatus status) {
        profile = status.profile();
        boolean removed = profile != null && profile.removed();
        showMenuItem(R.id.reports, status.moderator());
        showMenuItem(R.id.view_as_others, profile != null && !removed);
        showMenuItem(R.id.delete, profile != null && !removed);
        if (removed) {
            content.setText(getString(R.string.own_profile_removed));
        } else if (profile == null) {
            content.setText(getString(R.string.own_profile_empty));
            showAddButton(R.string.create_profile, this::openForm);
        } else {
            String name = getString(R.string.username_shown, profile.username());
            content.setText(profile.bio() == null ? name : name + "\n\n" + profile.bio());
            showAddButton(R.string.edit_profile, this::openForm);
        }
    }

    private void openForm() {
        startActivity(profile == null ? new Intent(this, ProfileFormActivity.class)
                : ProfileFormActivity.toEdit(this, profile));
    }
}
