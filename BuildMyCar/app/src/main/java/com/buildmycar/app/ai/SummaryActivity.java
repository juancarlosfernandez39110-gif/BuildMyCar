package com.buildmycar.app.ai;

import android.content.Context;
import android.content.Intent;

import com.buildmycar.app.R;
import com.buildmycar.app.subscription.SubscriptionActivity;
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
        // Con el resumen ya en pantalla, lo que cambie de la suscripción no debe borrarlo.
        boolean written = model.summary.getValue() != null && model.summary.getValue().isSuccess();
        if (status.canAsk()) {
            String left = AiTexts.requestsLeft(this, status);
            if (!written) {
                text.setText(getString(R.string.ai_summary_help) + "\n\n" + getString(R.string.ai_privacy)
                        + (left == null ? "" : "\n\n" + left));
            }
            showAddButton(R.string.create_summary, this::ask);
            return;
        }
        if (!written) {
            text.setText(AiTexts.whyNot(this, status));
        }
        if (status.isAvailable()) {
            showAddButton(R.string.see_plans, () -> startActivity(new Intent(this, SubscriptionActivity.class)));
        } else {
            setAddButtonVisible(false);
        }
    }

    private void ask() {
        model.ask(getIntent().getLongExtra(EXTRA_PROJECT_ID, 0));
    }
}
