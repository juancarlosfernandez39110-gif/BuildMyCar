package com.buildmycar.app.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.buildmycar.app.BuildMyCarApp;
import com.buildmycar.app.R;
import com.buildmycar.app.databinding.ActivityAuthBinding;
import com.buildmycar.app.garage.GarageActivity;
import com.buildmycar.app.network.ApiResult;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.FormErrors;
import com.buildmycar.app.ui.Screens;

import java.util.Map;

/** Inicio de sesión y creación de cuenta. */
public class AuthActivity extends AppCompatActivity {

    public static final String EXTRA_EXPIRED = "expired";

    private ActivityAuthBinding binding;
    private AuthViewModel model;
    private FormErrors errors;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAuthBinding.inflate(getLayoutInflater());
        Screens.show(this, binding.getRoot());
        model = ApiViewModel.of(this, AuthViewModel.class);
        errors = new FormErrors(Map.of("email", binding.emailLayout, "password", binding.passwordLayout),
                binding.error);

        if (savedInstanceState == null) {
            turnOnLights();
        }
        binding.save.setOnClickListener(view -> submit());
        binding.switchMode.setOnClickListener(view -> {
            model.registering = !model.registering;
            errors.clear();
            showMode();
        });
        showMode();

        model.registration.observe(this, result -> {
            showState(result);
            if (result.isSuccess()) {
                model.loginAfterRegistration();
                showMode();
            }
        });
        model.login.observe(this, result -> {
            showState(result);
            if (result.isSuccess()) {
                ((BuildMyCarApp) getApplication()).session().open(result.data().accessToken());
                startActivity(new Intent(this, GarageActivity.class));
                finish();
            }
        });

        if (savedInstanceState == null && getIntent().getBooleanExtra(EXTRA_EXPIRED, false)) {
            binding.error.setText(R.string.session_expired);
            binding.error.setVisibility(View.VISIBLE);
        }
    }

    /** Las luces del taller se encienden al llegar. */
    private void turnOnLights() {
        binding.studio.setAlpha(0.15f);
        binding.studio.animate().alpha(1).setStartDelay(150).setDuration(700);
    }

    private void submit() {
        // La contraseña se envía tal cual: los espacios pueden formar parte de ella.
        model.submit(binding.email.getText().toString().trim(), binding.password.getText().toString());
    }

    private void showMode() {
        binding.save.setText(model.registering ? R.string.register : R.string.login);
        binding.switchMode.setText(model.registering ? R.string.go_to_login : R.string.go_to_register);
        binding.passwordLayout.setHelperText(model.registering ? getString(R.string.password_help) : null);
    }

    private void showState(ApiResult<?> result) {
        binding.progress.setVisibility(result.isLoading() ? View.VISIBLE : View.INVISIBLE);
        binding.save.setEnabled(!result.isLoading());
        binding.switchMode.setEnabled(!result.isLoading());
        if (result.isLoading()) {
            errors.clear();
        } else if (result.error() != null) {
            errors.show(result.error());
        }
    }
}
