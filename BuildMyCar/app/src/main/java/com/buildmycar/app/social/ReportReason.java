package com.buildmycar.app.social;

import androidx.annotation.StringRes;

import com.buildmycar.app.R;

/** Los nombres son los de la API. */
public enum ReportReason {
    OFFENSIVE(R.string.reason_offensive),
    PERSONAL_DATA(R.string.reason_personal_data),
    STOLEN_PHOTOS(R.string.reason_stolen_photos),
    SPAM(R.string.reason_spam),
    OTHER(R.string.reason_other);

    @StringRes
    public final int label;

    ReportReason(@StringRes int label) {
        this.label = label;
    }
}
