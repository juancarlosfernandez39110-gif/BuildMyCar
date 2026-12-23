package com.buildmycar.app.social;

import android.content.Intent;
import android.view.View;

import com.buildmycar.app.R;
import com.buildmycar.app.databinding.ActivitySharingFormBinding;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.FormActivity;
import com.buildmycar.app.ui.Screens;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.Map;

/** Compartir un proyecto, cambiar lo que se enseña o dejar de compartirlo. Recibe el id del proyecto. */
public class SharingFormActivity extends FormActivity<Sharing> {

    private ActivitySharingFormBinding binding;
    private SharingFormViewModel model;

    @Override
    protected void createScreen() {
        binding = ActivitySharingFormBinding.inflate(getLayoutInflater());
        model = ApiViewModel.of(this, SharingFormViewModel.class);
        createForm(binding.getRoot(), binding.toolbar, binding.progress, binding.save, binding.error,
                Map.of("description", binding.descriptionLayout), model,
                R.string.share_project, R.string.share_project);
        model.loading.observe(this, result -> {
            if (result.isSuccess()) {
                showSharing(result.data());
            }
        });
        // Si falla no pasa nada: al compartir, el servidor explica que falta el perfil.
        model.profile.observe(this, result -> {
            if (result.isSuccess() && result.data().profile() == null) {
                askForProfile();
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (model != null) {
            model.loadProfile();
        }
    }

    @Override
    protected void fill(Sharing sharing) {
        binding.description.setText(sharing.description());
        binding.showCosts.setChecked(sharing.showCosts());
    }

    @Override
    protected Sharing read() {
        return new Sharing(text(binding.description), binding.showCosts.isChecked());
    }

    private void showSharing(Sharing sharing) {
        if (sharing.removed()) {
            binding.error.setText(R.string.share_removed);
            binding.error.setVisibility(View.VISIBLE);
            binding.save.setEnabled(false);
        } else if (sharing.shared() && binding.toolbar.getMenu().size() == 0) {
            binding.save.setText(R.string.save);
            binding.toolbar.inflateMenu(R.menu.sharing);
            binding.toolbar.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == R.id.view_as_others) {
                    startActivity(BuildActivity.of(this, id()));
                } else {
                    Screens.confirm(this, R.string.unshare_title, R.string.unshare_message, R.string.unshare,
                            () -> model.unshare(id()));
                }
                return true;
            });
        }
    }

    private void askForProfile() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.create_profile)
                .setMessage(R.string.share_needs_profile)
                .setNegativeButton(R.string.cancel, (dialog, which) -> finish())
                .setPositiveButton(R.string.create_profile,
                        (dialog, which) -> startActivity(new Intent(this, ProfileFormActivity.class)))
                .setCancelable(false)
                .show();
    }
}
