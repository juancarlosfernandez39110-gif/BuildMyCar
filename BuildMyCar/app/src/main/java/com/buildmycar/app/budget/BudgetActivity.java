package com.buildmycar.app.budget;

import android.content.Context;
import android.content.Intent;

import com.buildmycar.app.R;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.LoadingActivity;

import java.util.ArrayList;
import java.util.List;

/** Presupuesto de un proyecto o de un coche: el total y cada categoría. */
public class BudgetActivity extends LoadingActivity {

    private static final String EXTRA_CAR_ID = "carId";
    private static final String EXTRA_PROJECT_ID = "projectId";

    private final BudgetAdapter cards = new BudgetAdapter(null);
    private BudgetViewModel model;

    public static Intent ofCar(Context context, long carId) {
        return new Intent(context, BudgetActivity.class).putExtra(EXTRA_CAR_ID, carId);
    }

    public static Intent ofProject(Context context, long projectId) {
        return new Intent(context, BudgetActivity.class).putExtra(EXTRA_PROJECT_ID, projectId);
    }

    @Override
    protected void createScreen() {
        model = ApiViewModel.of(this, BudgetViewModel.class);
        createContent(cards);
        setTitle(getString(isOfCar() ? R.string.budget_of_car : R.string.budget_of_project));
        observe(model.budget, this::load, this::showBudget);
    }

    @Override
    protected void load() {
        if (isOfCar()) {
            model.loadCar(getIntent().getLongExtra(EXTRA_CAR_ID, 0));
        } else {
            model.loadProject(getIntent().getLongExtra(EXTRA_PROJECT_ID, 0));
        }
    }

    private void showBudget(Budget budget) {
        List<BudgetAdapter.Card> items = new ArrayList<>();
        items.add(new BudgetAdapter.Card(getString(R.string.budget_total), budget.total()));
        for (Budget.CategoryBudget category : budget.categories()) {
            items.add(new BudgetAdapter.Card(getString(category.category().label), category.total(),
                    category.category().icon));
        }
        cards.submitList(items);
    }

    private boolean isOfCar() {
        return getIntent().hasExtra(EXTRA_CAR_ID);
    }
}
