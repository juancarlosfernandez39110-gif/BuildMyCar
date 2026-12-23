package com.buildmycar.app.modification;

import androidx.annotation.StringRes;

import com.buildmycar.app.R;

/** Los nombres son los de la API. */
public enum ModificationStatus {
    PLANNED(R.string.status_planned),
    PURCHASED(R.string.status_purchased),
    INSTALLED(R.string.status_installed),
    DISCARDED(R.string.status_discarded);

    @StringRes
    public final int label;

    ModificationStatus(@StringRes int label) {
        this.label = label;
    }
}
