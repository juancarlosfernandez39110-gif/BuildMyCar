package com.buildmycar.app.ui;

import androidx.annotation.MenuRes;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.buildmycar.app.R;
import com.buildmycar.app.budget.Budget;
import com.buildmycar.app.budget.BudgetAdapter;
import com.buildmycar.app.network.ApiRequest;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Pantalla con cabecera opcional, lista y botón de añadir. */
public abstract class ListActivity extends LoadingActivity {

    private final CoverAdapter cover = new CoverAdapter(this::openPhotos);
    private final TextAdapter header = new TextAdapter();
    private final BudgetAdapter budget = new BudgetAdapter(this::openBudget);
    private final RowAdapter above = new RowAdapter(this::openShortcut);
    private final RowAdapter rows = new RowAdapter(this::openItem);
    private final TextAdapter footer = new TextAdapter();
    private final RowAdapter below = new RowAdapter(this::openShortcut);
    private final ConcatAdapter content =
            new ConcatAdapter(cover, header, budget, above, rows, footer, below);

    protected abstract void openItem(long id);

    protected abstract void addItem();

    /** Solo se llama en las pantallas que muestran un presupuesto. */
    protected void openBudget() {
    }

    /** Solo se llama en las pantallas con foto de portada. */
    protected void openPhotos() {
    }

    /** Solo se llama en las pantallas con filas propias encima o debajo de la lista. */
    protected void openShortcut(long id) {
    }

    protected final void createList(@MenuRes int menu, @StringRes int addText) {
        createList(addText);
        createMenu(menu);
    }

    protected final void createList(@StringRes int addText) {
        createContent(content);
        showAddButton(addText, this::addItem);
    }

    /** Añade otro apartado debajo de la lista. */
    protected final void addBelow(RecyclerView.Adapter<?> section) {
        content.addAdapter(section);
    }

    protected final void hideBackButton() {
        binding.toolbar.setNavigationIcon(null);
    }

    /** Foto de portada sobre la lista; con null, invita a añadir la primera. */
    protected final void setCover(@Nullable Long photoId) {
        cover.show(photoId);
    }

    /** Botón sobre la portada que abre el coche en 3D. */
    protected final void show3dButton(Runnable onClick) {
        cover.set3dButton(onClick);
    }

    protected final void setHeader(@Nullable String text) {
        header.setText(text);
    }

    /** Filas sobre la lista que abren otra cosa, como un aviso. */
    protected final void showAbove(List<Row> items) {
        above.submitList(items);
    }

    /** Como las anteriores, pero al final: no empujan la lista hacia abajo. */
    protected final void showBelow(List<Row> items) {
        below.submitList(items);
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
