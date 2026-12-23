package com.buildmycar.app.ai;

import android.content.Context;
import android.content.Intent;
import android.view.View;

import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.buildmycar.app.R;
import com.buildmycar.app.databinding.ViewSuggestionsFormBinding;
import com.buildmycar.app.subscription.SubscriptionActivity;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.FormActivity;
import com.buildmycar.app.ui.ListActivity;
import com.buildmycar.app.ui.Numbers;
import com.buildmycar.app.ui.Row;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/** Propone piezas para un objetivo. No añade ninguna hasta que el usuario lo pide. */
public class SuggestionsActivity extends ListActivity {

    private static final String EXTRA_PROJECT_ID = "projectId";

    private ViewSuggestionsFormBinding form;
    private SuggestionsViewModel model;

    public static Intent of(Context context, long projectId) {
        return new Intent(context, SuggestionsActivity.class).putExtra(EXTRA_PROJECT_ID, projectId);
    }

    @Override
    protected void createScreen() {
        model = ApiViewModel.of(this, SuggestionsViewModel.class);
        createList(R.string.change_goal);
        setTitle(getString(R.string.ai_suggestions));
        form = ViewSuggestionsFormBinding.inflate(getLayoutInflater());
        showFilters(form.getRoot());
        FormActivity.acceptCosts(form.budget);
        form.ask.setOnClickListener(view -> ask());
        showState();

        observe(model.status, this::load, status -> showState());
        model.suggestions.observe(this, result -> showState());
        observe(model.suggestions, () -> model.retryAsk(projectId()), result -> load());
        observe(model.adding, () -> model.retryAdd(projectId()), modification -> {
            model.markAdded();
            showState();
        });
    }

    @Override
    protected void load() {
        model.loadStatus();
    }

    private void ask() {
        String goal = FormActivity.text(form.goal);
        String budgetText = FormActivity.text(form.budget);
        BigDecimal budget = Numbers.parseCost(budgetText);
        boolean validBudget = budgetText == null || (budget != null && budget.signum() > 0);
        form.goalLayout.setError(goal == null ? getString(R.string.goal_missing) : null);
        form.budgetLayout.setError(validBudget ? null : getString(R.string.invalid_cost));
        if (goal == null || !validBudget) {
            return;
        }
        WindowCompat.getInsetsController(getWindow(), form.getRoot()).hide(WindowInsetsCompat.Type.ime());
        model.ask(projectId(), new SuggestionsQuery(goal, budget));
    }

    /** Enseña el formulario o las ideas, nunca los dos: juntos no caben en un móvil. */
    private void showState() {
        Suggestions result = model.changingGoal ? null : model.result();
        boolean canAsk = model.canAsk();
        form.getRoot().setVisibility(canAsk && result == null ? View.VISIBLE : View.GONE);
        form.ask.setEnabled(!model.suggestions.isRunning());
        setAddButtonVisible(result != null);
        if (result != null) {
            showAddButton(R.string.change_goal, this::addItem);
            setHeader(result.advice());
            showRows(result.suggestions().stream().map(this::toRow).collect(Collectors.toList()),
                    describeTotal(result), false);
            return;
        }
        AiStatus status = model.latestStatus();
        if (status != null && status.isAvailable() && !canAsk) {
            showAddButton(R.string.see_plans, () -> startActivity(new Intent(this, SubscriptionActivity.class)));
        }
        setHeader(status == null ? null : canAsk ? AiTexts.requestsLeft(this, status) : AiTexts.whyNot(this, status));
        showRows(List.of(), null, false);
    }

    private Row toRow(Suggestions.Suggestion suggestion) {
        long id = suggestion.part().id();
        String category = getString(suggestion.part().category().label);
        return new Row(id, suggestion.part().fullName(),
                model.added.contains(id) ? getString(R.string.suggestion_added, category) : category,
                costOf(suggestion) + "\n" + suggestion.reason(), suggestion.part().category().icon);
    }

    private String costOf(Suggestions.Suggestion suggestion) {
        String price = Numbers.formatCost(suggestion.part().price());
        String cost = suggestion.quantity() == 1 ? price : getString(R.string.modification_units,
                suggestion.quantity(), price, Numbers.formatCost(suggestion.total()));
        return suggestion.part().isEstimated() ? getString(R.string.estimated_price, cost) : cost;
    }

    private String describeTotal(Suggestions result) {
        String warning = getString(R.string.ai_warning) + " " + getString(R.string.check_part);
        if (result.suggestions().isEmpty()) {
            return getString(R.string.suggestions_empty) + "\n\n" + getString(R.string.ai_warning);
        }
        String total = getString(R.string.suggestions_total, Numbers.formatCost(result.total()));
        if (result.overBudget().signum() > 0) {
            total += "\n" + getString(R.string.suggestions_over_budget, Numbers.formatCost(result.overBudget()));
        }
        return total + "\n\n" + warning;
    }

    @Override
    protected void openItem(long partId) {
        Suggestions result = model.result();
        if (result == null) {
            return;
        }
        result.suggestions().stream().filter(item -> item.part().id() == partId).findFirst().ifPresent(item -> {
            MaterialAlertDialogBuilder dialog = new MaterialAlertDialogBuilder(this)
                    .setTitle(item.part().fullName())
                    .setMessage(costOf(item) + "\n\n" + item.reason())
                    .setNegativeButton(R.string.close, null);
            if (!model.added.contains(partId)) {
                dialog.setPositiveButton(R.string.add_to_project, (view, which) -> model.add(projectId(), item));
            }
            dialog.show();
        });
    }

    /** El botón flotante vuelve al formulario, con lo que ya estaba escrito. */
    @Override
    protected void addItem() {
        model.changingGoal = true;
        showState();
    }

    private long projectId() {
        return getIntent().getLongExtra(EXTRA_PROJECT_ID, 0);
    }
}
