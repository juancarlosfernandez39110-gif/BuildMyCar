package com.buildmycar.app.subscription;

import androidx.annotation.StringRes;

import com.buildmycar.app.R;

/** De menos a más. */
public enum Plan {
    BASIC(R.string.plan_basic),
    PREMIUM(R.string.plan_premium);

    @StringRes
    public final int label;

    Plan(@StringRes int label) {
        this.label = label;
    }
}
