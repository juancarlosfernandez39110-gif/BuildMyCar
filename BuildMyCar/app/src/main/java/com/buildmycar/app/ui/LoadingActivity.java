package com.buildmycar.app.ui;

import android.view.View;

import androidx.annotation.IdRes;
import androidx.annotation.MenuRes;
import androidx.annotation.StringRes;
import androidx.recyclerview.widget.RecyclerView;

import com.buildmycar.app.R;
import com.buildmycar.app.databinding.ActivityListBinding;
import com.buildmycar.app.network.ApiError;
import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.network.ApiResult;
import com.buildmycar.app.session.SessionActivity;
import com.google.android.material.snackbar.Snackbar;

import java.util.function.Consumer;

/** Pantalla que muestra datos de la API y los actualiza cada vez que aparece. */
public abstract class LoadingActivity extends SessionActivity {

    ActivityListBinding binding;
    private Snackbar failure;

    protected abstract void load();

    protected final void createContent(RecyclerView.Adapter<?> content) {
        binding = ActivityListBinding.inflate(getLayoutInflater());
        Screens.show(this, binding.getRoot());
        binding.list.setAdapter(content);
        binding.toolbar.setNavigationOnClickListener(view -> finish());
    }

    protected final void createMenu(@MenuRes int menu) {
        binding.toolbar.inflateMenu(menu);
        binding.toolbar.setOnMenuItemClickListener(item -> {
            onMenuItem(item.getItemId());
            return true;
        });
    }

    /** Solo se llama en las pantallas con menú. */
    protected void onMenuItem(int itemId) {
    }

    /** Para las opciones que dependen de los datos. */
    protected final void showMenuItem(@IdRes int item, boolean visible) {
        binding.toolbar.getMenu().findItem(item).setVisible(visible);
    }

    /** Coloca un buscador fijo sobre la lista. */
    protected final void showFilters(View filters) {
        binding.filters.addView(filters);
    }

    protected final void showAddButton(@StringRes int text, Runnable onClick) {
        binding.add.setVisibility(View.VISIBLE);
        binding.add.setText(text);
        binding.add.setOnClickListener(view -> onClick.run());
    }

    protected final void setAddButtonVisible(boolean visible) {
        binding.add.setVisibility(visible ? View.VISIBLE : View.GONE);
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
