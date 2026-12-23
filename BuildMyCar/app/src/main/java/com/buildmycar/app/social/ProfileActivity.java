package com.buildmycar.app.social;

import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import androidx.recyclerview.widget.ConcatAdapter;

import com.buildmycar.app.R;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.LoadingActivity;
import com.buildmycar.app.ui.RowAdapter;
import com.buildmycar.app.ui.TextAdapter;

import java.util.stream.Collectors;

/** Perfil público de un usuario con los builds que comparte. */
public class ProfileActivity extends LoadingActivity {

    private static final String EXTRA_USERNAME = "username";

    private final TextAdapter bio = new TextAdapter();
    private final RowAdapter builds = new RowAdapter(id -> startActivity(BuildActivity.of(this, id)));
    private final TextAdapter footer = new TextAdapter();
    private ProfileViewModel model;
    private String username;

    public static Intent of(Context context, String username) {
        return new Intent(context, ProfileActivity.class).putExtra(EXTRA_USERNAME, username);
    }

    @Override
    protected void createScreen() {
        username = getIntent().getStringExtra(EXTRA_USERNAME);
        model = ApiViewModel.of(this, ProfileViewModel.class);
        createContent(new ConcatAdapter(bio, builds, footer));
        createMenu(R.menu.profile);
        setTitle(getString(R.string.username_shown, username));
        observe(model.profile, this::load, this::showProfile);
        observe(model.reporting, () -> model.retryReport(username),
                nothing -> Toast.makeText(this, R.string.report_sent, Toast.LENGTH_LONG).show());
    }

    @Override
    protected void load() {
        model.load(username);
    }

    @Override
    protected void onMenuItem(int itemId) {
        ReportDialog.show(this, report -> model.report(username, report));
    }

    private void showProfile(Profile profile) {
        showMenuItem(R.id.report, !profile.own());
        bio.setText(profile.bio());
        builds.submitList(profile.builds().stream().map(build -> build.toRow(this, false))
                .collect(Collectors.toList()));
        footer.setText(profile.builds().isEmpty() ? getString(R.string.profile_builds_empty) : null);
    }
}
