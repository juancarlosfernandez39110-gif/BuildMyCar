package com.buildmycar.app.ui;

import android.view.View;

import androidx.annotation.MenuRes;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.recyclerview.widget.ConcatAdapter;

import com.buildmycar.app.R;
import com.buildmycar.app.budget.Budget;
import com.buildmycar.app.budget.BudgetAdapter;
import com.buildmycar.app.network.ApiRequest;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Pantalla con cabecera opcional, lista y botón de añadir. */
public abstract class ListActivity extends LoadingActivity {

    private final TextAdapter header = new TextAdapter();
    private final BudgetAdapter budget = new BudgetAdapter(this::openBudget);
    private final RowAdapter rows = new RowAdapter(this::openItem);
    private final TextAdapter footer = new TextAdapter();

    protected abstract void openItem(long id);

    protected abstract void addItem();

    /** Solo se llama en las pantallas con menú. */
    protected void onMenuItem(int itemId) {
    }

    /** Solo se llama en las pantallas que muestran un presupuesto. */
    protected void openBudget() {
    }

    protected final void createList(@MenuRes int menu, @StringRes int addText) {
        createList(addText);
        binding.toolbar.inflateMenu(menu);
        binding.toolbar.setOnMenuItemClickListener(item -> {
            onMenuItem(item.getItemId());
            return true;
        });
    }

    protected final void createList(@StringRes int addText) {
        createContent(new ConcatAdapter(header, budget, rows, footer));
        binding.add.setVisibility(View.VISIBLE);
        binding.add.setText(addText);
        binding.add.setOnClickListener(view -> addItem());
    }

    protected final void hideBackButton() {
        binding.toolbar.setNavigationIcon(null);
    }

    protected final void setHeader(String text) {
        header.setText(text);
    }

    /** Muestra el total sobre la lista, en cuanto hay alguna modificación. */
    protected final void observeBudget(ApiRequest<Budget> request) {
        observe(request, this::load, result -> budget.submitList(result.isEmpty() ? List.of()
                : List.of(new BudgetAdapter.Card(getString(R.string.budget), result.total()))));
    }

    protected final <T> void observeList(ApiRequest<List<T>> request, @StringRes int emptyText,
            Function<T, Row> toRow) {
        observe(request, this::load, items -> showRows(items.stream().map(toRow).collect(Collectors.toList()),
                items.isEmpty() ? getString(emptyText) : null, false));
    }

    /** El mensaje, si lo hay, va debajo de las filas. */
    protected final void showRows(List<Row> items, @Nullable String message, boolean scrollToTop) {
        rows.submitList(items, () -> {
            if (scrollToTop) {
                binding.list.scrollToPosition(0);
            }
        });
        footer.setText(message);
    }
}
