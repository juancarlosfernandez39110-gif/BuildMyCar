package com.buildmycar.app.maintenance;

import androidx.annotation.StringRes;

import com.buildmycar.app.R;

/** Los nombres son los de la API. */
public enum MaintenanceType {
    OIL(R.string.maintenance_oil),
    SERVICE(R.string.maintenance_service),
    ITV(R.string.maintenance_itv),
    INSURANCE(R.string.maintenance_insurance),
    ROAD_TAX(R.string.maintenance_road_tax),
    TYRES(R.string.maintenance_tyres),
    BRAKES(R.string.maintenance_brakes),
    TIMING_BELT(R.string.maintenance_timing_belt),
    BATTERY(R.string.maintenance_battery),
    REPAIR(R.string.maintenance_repair),
    OTHER(R.string.maintenance_other);

    @StringRes
    public final int label;

    MaintenanceType(@StringRes int label) {
        this.label = label;
    }
}
