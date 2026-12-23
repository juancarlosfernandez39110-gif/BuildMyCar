package com.buildmycar.app.power;

import androidx.annotation.Nullable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/** Mejora de potencia, tal como la envía y la recibe la API. */
public final class PowerGain {

    @Nullable
    private Long id;
    private long carId;
    private final PowerSource source;
    private final String measuredOn;

    /** Solo al enviarla; al recibirla, los CV están en el resultado y las piezas, en su lista. */
    @Nullable
    private final BigDecimal powerBefore;
    @Nullable
    private final BigDecimal powerAfter;
    private final Set<Long> modificationIds;

    private PowerPerEuro result;
    private List<PowerPart> parts;

    PowerGain(@Nullable BigDecimal powerBefore, @Nullable BigDecimal powerAfter, PowerSource source,
            LocalDate measuredOn, Set<Long> modificationIds) {
        this.powerBefore = powerBefore;
        this.powerAfter = powerAfter;
        this.source = source;
        this.measuredOn = measuredOn.toString();
        this.modificationIds = modificationIds;
    }

    /** Null hasta que se guarda. */
    @Nullable
    public Long id() {
        return id;
    }

    long carId() {
        return carId;
    }

    PowerSource source() {
        return source;
    }

    LocalDate measuredOn() {
        return LocalDate.parse(measuredOn);
    }

    PowerPerEuro result() {
        return result;
    }

    List<PowerPart> parts() {
        return parts;
    }
}
