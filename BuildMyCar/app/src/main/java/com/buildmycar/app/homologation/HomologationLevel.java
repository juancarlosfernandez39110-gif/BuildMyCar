package com.buildmycar.app.homologation;

import androidx.annotation.StringRes;

import com.buildmycar.app.R;

/** Si una modificación suele ser una reforma, que hay que tramitar en la ITV. */
public enum HomologationLevel {
    REFORM(R.string.homologation_reform),
    DEPENDS(R.string.homologation_depends),
    NOT_REFORM(R.string.homologation_not_reform);

    @StringRes
    public final int label;

    HomologationLevel(@StringRes int label) {
        this.label = label;
    }
}
