package com.buildmycar.app.power;

import androidx.annotation.StringRes;

import com.buildmycar.app.R;

/** De dónde salen los CV. Los nombres son los de la API. */
public enum PowerSource {
    DYNO(R.string.power_source_dyno),
    MANUFACTURER(R.string.power_source_manufacturer),
    ESTIMATE(R.string.power_source_estimate);

    @StringRes
    public final int label;

    PowerSource(@StringRes int label) {
        this.label = label;
    }
}
