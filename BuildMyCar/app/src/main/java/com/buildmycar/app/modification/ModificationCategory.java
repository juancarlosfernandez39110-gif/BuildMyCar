package com.buildmycar.app.modification;

import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;

import com.buildmycar.app.R;

/** Los nombres son los de la API. */
public enum ModificationCategory {
    ENGINE(R.string.category_engine, R.drawable.ic_category_engine),
    EXHAUST(R.string.category_exhaust, R.drawable.ic_category_exhaust),
    TRANSMISSION(R.string.category_transmission, R.drawable.ic_category_transmission),
    SUSPENSION(R.string.category_suspension, R.drawable.ic_category_suspension),
    BRAKES(R.string.category_brakes, R.drawable.ic_category_brakes),
    WHEELS(R.string.category_wheels, R.drawable.ic_category_wheels),
    EXTERIOR(R.string.category_exterior, R.drawable.ic_category_exterior),
    INTERIOR(R.string.category_interior, R.drawable.ic_category_interior),
    ELECTRONICS(R.string.category_electronics, R.drawable.ic_category_electronics),
    OTHER(R.string.category_other, R.drawable.ic_category_other);

    @StringRes
    public final int label;

    @DrawableRes
    public final int icon;

    ModificationCategory(@StringRes int label, @DrawableRes int icon) {
        this.label = label;
        this.icon = icon;
    }
}
