package com.buildmycar.app.modification;

import androidx.annotation.StringRes;

import com.buildmycar.app.R;

/** Los nombres son los de la API. */
public enum ModificationCategory {
    ENGINE(R.string.category_engine),
    EXHAUST(R.string.category_exhaust),
    TRANSMISSION(R.string.category_transmission),
    SUSPENSION(R.string.category_suspension),
    BRAKES(R.string.category_brakes),
    WHEELS(R.string.category_wheels),
    EXTERIOR(R.string.category_exterior),
    INTERIOR(R.string.category_interior),
    ELECTRONICS(R.string.category_electronics),
    OTHER(R.string.category_other);

    @StringRes
    public final int label;

    ModificationCategory(@StringRes int label) {
        this.label = label;
    }
}
