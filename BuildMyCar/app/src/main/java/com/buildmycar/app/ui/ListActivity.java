package com.buildmycar.app.ui;

import android.view.View;

import androidx.annotation.MenuRes;
import androidx.annotation.StringRes;
import androidx.recyclerview.widget.ConcatAdapter;

import com.buildmycar.app.R;
import com.buildmycar.app.databinding.ActivityListBinding;
import com.buildmycar.app.network.ApiError;
import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.network.ApiResult;
import com.buildmycar.app.session.SessionActivity;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Pantalla con cabecera opcional, lista y botón de añadir. Se actualiza cada vez que se muestra. */
public abstract class ListActivity extends SessionActivity {

    private ActivityListBinding binding;
    private final TextAdapter header = new TextAdapter();
    private final RowAdapter rows = new RowAdapter(this::openItem);
    private final TextAdapter emptyMessage = new TextAdapter();
    private Snackbar failure;

    protected abstract void load();

    protected abstract void openItem(long id);

    protected abstract void addItem();

    protected abstract void onMenuItem(int itemId);

    protected final void createList(@MenuRes int menu, @StringRes int addText) {
        binding = ActivityListBinding.inflate(getLayoutInflater());
        Screens.show(this, binding.getRoot());
        binding.list.setAdapter(new ConcatAdapter(header, rows, emptyMessage));
        binding.add.setText(addText);
        binding.add.setOnClickListener(view -> addItem());
        binding.toolbar.inflateMenu(menu);
        binding.toolbar.setOnMenuItemClickListener(item -> {
            onMenuItem(item.getItemId());
            return true;
        });
    }

    protected final void showBackButton() {
        binding.toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        binding.toolbar.setNavigationContentDescription(R.string.back);
        binding.toolbar.setNavigationOnClickListener(view -> finish());
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (binding != null) {
            load();
        }
    }

    @Override
    public void setTitle(CharSequence title) {
        super.setTitle(title);
        binding.toolbar.setTitle(title);
    }

    protected final void setHeader(String text) {
        header.setText(text);
    }

    protected final <T> void observeList(ApiRequest<List<T>> request, @StringRes int emptyText,
            Function<T, Row> toRow) {
        observe(request, this::load, items -> {
            rows.submitList(items.stream().map(toRow).collect(Collectors.toList()));
            emptyMessage.setText(items.isEmpty() ? getString(emptyText) : null);
        });
    }

    /** Muestra el progreso y los fallos de una petición, y entrega el resultado si va bien. */
    protected final <T> void observe(ApiRequest<T> request, Runnable retry, Consumer<T> onSuccess) {
        request.observe(this, result -> {
            showProgress(result);
            if (result.isSuccess()) {
                onSuccess.accept(result.data());
            } else if (result.error() != null && !closedByServer(result.error())) {
                showFailure(result.error(), retry);
            }
        });
    }

    private void showProgress(ApiResult<?> result) {
        binding.progress.setVisibility(result.isLoading() ? View.VISIBLE : View.INVISIBLE);
        if (result.isLoading() && failure != null) {
            failure.dismiss();
            failure = null;
        }
    }

    private void showFailure(ApiError error, Runnable retry) {
        failure = Snackbar.make(binding.content, error.message(this), Snackbar.LENGTH_INDEFINITE)
                .setAction(R.string.retry, view -> retry.run());
        failure.show();
    }
}
