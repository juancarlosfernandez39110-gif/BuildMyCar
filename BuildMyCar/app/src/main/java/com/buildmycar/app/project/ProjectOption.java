package com.buildmycar.app.project;

import android.content.Context;

import com.buildmycar.app.R;

/** Un proyecto y su coche, para elegir entre todos los del usuario. */
public final class ProjectOption {

    private long id;
    private String name;
    private String carBrand;
    private String carModel;

    public long id() {
        return id;
    }

    public String label(Context context) {
        return context.getString(R.string.project_option, carBrand, carModel, name);
    }
}
