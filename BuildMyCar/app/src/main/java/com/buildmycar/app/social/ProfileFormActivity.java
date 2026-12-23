package com.buildmycar.app.social;

import android.content.Context;
import android.content.Intent;

import com.buildmycar.app.R;
import com.buildmycar.app.databinding.ActivityProfileFormBinding;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.FormActivity;

import java.util.Map;

/** Datos del perfil público. */
public class ProfileFormActivity extends FormActivity<OwnProfile> {

    private static final String EXTRA_USERNAME = "username";
    private static final String EXTRA_BIO = "bio";

    private ActivityProfileFormBinding binding;

    public static Intent toEdit(Context context, OwnProfile profile) {
        return new Intent(context, ProfileFormActivity.class)
                .putExtra(EXTRA_USERNAME, profile.username())
                .putExtra(EXTRA_BIO, profile.bio());
    }

    @Override
    protected void createScreen() {
        binding = ActivityProfileFormBinding.inflate(getLayoutInflater());
        int title = getIntent().hasExtra(EXTRA_USERNAME) ? R.string.edit_profile : R.string.create_profile;
        createForm(binding.getRoot(), binding.toolbar, binding.progress, binding.save, binding.error,
                Map.of("username", binding.usernameLayout, "bio", binding.bioLayout),
                ApiViewModel.of(this, ProfileFormViewModel.class), title, title);
        // Al girar la pantalla, Android pone después lo que se había escrito.
        fill(new OwnProfile(getIntent().getStringExtra(EXTRA_USERNAME), getIntent().getStringExtra(EXTRA_BIO)));
    }

    @Override
    protected void fill(OwnProfile profile) {
        binding.username.setText(profile.username());
        binding.bio.setText(profile.bio());
    }

    @Override
    protected OwnProfile read() {
        return new OwnProfile(text(binding.username), text(binding.bio));
    }
}
