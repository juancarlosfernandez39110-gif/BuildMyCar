package com.buildmycar.app.ui;

import android.text.Editable;
import android.text.TextWatcher;

import java.util.function.Consumer;

/** Avisa de lo escrito en un buscador, sin espacios en los extremos. */
public final class SearchWatcher implements TextWatcher {

    /** Lo que conviene esperar mientras se escribe, para no buscar con cada letra. */
    public static final long DELAY_MS = 300;

    private final Consumer<String> onText;

    public SearchWatcher(Consumer<String> onText) {
        this.onText = onText;
    }

    @Override
    public void beforeTextChanged(CharSequence text, int start, int count, int after) {
    }

    @Override
    public void onTextChanged(CharSequence text, int start, int before, int count) {
    }

    @Override
    public void afterTextChanged(Editable text) {
        onText.accept(text.toString().trim());
    }
}
