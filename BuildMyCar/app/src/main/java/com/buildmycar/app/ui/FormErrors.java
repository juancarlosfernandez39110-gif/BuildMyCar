package com.buildmycar.app.ui;

import android.view.View;
import android.widget.TextView;

import com.buildmycar.app.network.ApiError;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Map;

/** Coloca cada error junto a su campo, y los que no son de ningún campo en un texto general. */
public final class FormErrors {

    private final Map<String, TextInputLayout> fields;
    private final TextView general;

    /** Las claves son los nombres de los campos en la API. */
    public FormErrors(Map<String, TextInputLayout> fields, TextView general) {
        this.fields = fields;
        this.general = general;
    }

    public void clear() {
        fields.values().forEach(field -> field.setError(null));
        general.setVisibility(View.GONE);
    }

    public void show(ApiError error) {
        clear();
        boolean allPlaced = !error.fieldErrors().isEmpty();
        for (Map.Entry<String, String> entry : error.fieldErrors().entrySet()) {
            TextInputLayout field = fields.get(entry.getKey());
            if (field == null) {
                allPlaced = false;
            } else {
                field.setError(entry.getValue());
            }
        }
        if (!allPlaced) {
            general.setText(error.message(general.getContext()));
            general.setVisibility(View.VISIBLE);
        }
    }
}
