package com.buildmycar.app.ai;

import android.content.Context;
import android.content.Intent;

import com.buildmycar.app.R;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.LoadingActivity;
import com.buildmycar.app.ui.TextAdapter;

/** Resumen de un proyecto escrito por la IA, cuando el usuario lo pide. */
public class SummaryActivity extends LoadingActivity {

    private static final String EXTRA_PROJECT_ID = "projectId";

    private final TextAdapter text = new TextAdapter();
    private SummaryViewModel model;

    public static Intent of(Context context, long projectId) {
        return new Intent(context, SummaryActivity.class).putExtra(EXTRA_PROJECT_ID, projectId);
    }

    @Override
    protected void createScreen() {
        model = ApiViewModel.of(this, SummaryViewModel.class);
        createContent(text);
        setTitle(getString(R.string.ai_summary));
        observe(model.status, this::load, this::showStatus);
        observe(model.summary, this::ask, summary ->
                text.setText(summary.summary() + "\n\n" + getString(R.string.ai_warning)));
    }

    @Override
    protected void load() {
        model.loadStatus();
    }

    private void showStatus(AiStatus status) {
        if (status.isAvailable()) {
            text.setText(getString(R.string.ai_summary_help) + "\n\n" + getString(R.string.ai_privacy));
            showAddButton(R.string.create_summary, this::ask);
        } else {
            text.setText(getString(R.string.ai_unavailable));
        }
    }

    private void ask() {
        model.ask(getIntent().getLongExtra(EXTRA_PROJECT_ID, 0));
    }
}
