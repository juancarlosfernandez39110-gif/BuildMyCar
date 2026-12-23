package com.buildmycar.app.ui;

import android.text.Editable;
import android.text.method.DigitsKeyListener;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.buildmycar.app.R;
import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.network.ApiResult;
import com.buildmycar.app.session.SessionActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Map;

/** Formulario de alta y edición: carga, valida, guarda y se cierra al terminar. */
public abstract class FormActivity<T> extends SessionActivity {

    /** Id del dato que se edita; si falta, se crea uno nuevo. */
    public static final String EXTRA_ID = "id";
    /** Id del dato al que pertenecerá el nuevo: el coche de un proyecto, o el proyecto de una modificación. */
    public static final String EXTRA_PARENT_ID = "parentId";

    private static final long NONE = -1;

    private FormViewModel<T> model;
    private FormErrors errors;
    private View progress;
    private View save;

    protected abstract void fill(T item);

    /** Lee el formulario. Si algo no se puede leer, marca el campo y devuelve null. */
    @Nullable
    protected abstract T read();

    protected final void createForm(View root, MaterialToolbar toolbar, View progress, View save, TextView error,
            Map<String, TextInputLayout> fields, FormViewModel<T> model,
            @StringRes int createTitle, @StringRes int editTitle) {
        this.model = model;
        this.progress = progress;
        this.save = save;
        errors = new FormErrors(fields, error);
        Screens.show(this, root);
        setTitle(isEditing() ? editTitle : createTitle);
        toolbar.setTitle(getTitle());
        toolbar.setNavigationOnClickListener(view -> finish());
        save.setOnClickListener(view -> save());
        model.loading.observe(this, this::onLoaded);
        observeAndClose(model.saving);
        observeAndClose(model.deleting);
        if (isEditing() && !model.filled && !model.loading.isRunning()) {
            load();
        }
    }

    protected final boolean isEditing() {
        return id() != NONE;
    }

    protected final long id() {
        return getIntent().getLongExtra(EXTRA_ID, NONE);
    }

    /** Texto sin espacios en los extremos, o null si está vacío. */
    @Nullable
    protected static String text(EditText view) {
        Editable value = view.getText();
        String text = value == null ? "" : value.toString().trim();
        return text.isEmpty() ? null : text;
    }

    /** El teclado numérico solo acepta el punto; en España los decimales se escriben con coma. */
    protected static void acceptCosts(EditText view) {
        view.setKeyListener(DigitsKeyListener.getInstance("0123456789.,"));
    }

    /** Marca el campo si no se puede leer. Un importe vacío es legible: si es obligatorio, lo dice la API. */
    protected final boolean checkCost(EditText view, TextInputLayout layout) {
        String text = text(view);
        if (text == null || Numbers.parseCost(text) != null) {
            return true;
        }
        layout.setError(getString(R.string.invalid_cost));
        return false;
    }

    private void load() {
        model.loading.run(model.loadCall(id()));
    }

    private void save() {
        if (isEditing() && !model.filled) {
            // La carga falló: el botón sirve para reintentarla, nunca para guardar un formulario vacío.
            load();
            return;
        }
        errors.clear();
        T item = read();
        if (item != null) {
            model.saving.run(isEditing()
                    ? model.updateCall(id(), item)
                    : model.createCall(getIntent().getLongExtra(EXTRA_PARENT_ID, NONE), item));
        }
    }

    private void onLoaded(ApiResult<T> result) {
        showState(result);
        if (result.isSuccess() && !model.filled) {
            model.filled = true;
            fill(result.data());
        }
    }

    private void observeAndClose(ApiRequest<?> request) {
        request.observe(this, result -> {
            showState(result);
            if (result.isSuccess()) {
                finish();
            }
        });
    }

    private void showState(ApiResult<?> result) {
        progress.setVisibility(result.isLoading() ? View.VISIBLE : View.INVISIBLE);
        save.setEnabled(!result.isLoading());
        if (result.isLoading()) {
            errors.clear();
        } else if (result.error() != null && !closedByServer(result.error())) {
            errors.show(result.error());
        }
    }
}
