package com.buildmycar.app.photo;

import androidx.annotation.StringRes;

import com.buildmycar.app.R;

/** Los nombres son los de la API. */
public enum PhotoStage {
    BEFORE(R.string.stage_before),
    DURING(R.string.stage_during),
    AFTER(R.string.stage_after);

    @StringRes
    public final int label;

    PhotoStage(@StringRes int label) {
        this.label = label;
    }
}
