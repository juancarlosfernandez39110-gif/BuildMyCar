package com.buildmycar.app.power;

import androidx.annotation.Nullable;

import java.util.List;

/** Mejoras de potencia de un coche, de la más reciente a la más antigua, tal como las envía la API. */
public record CarPower(@Nullable PowerPerEuro total, @Nullable Long bestId, List<PowerGain> gains) {

    /** Si alguna mejora completa tiene piezas, el total también. */
    boolean totalHasParts() {
        return gains.stream().anyMatch(gain -> gain.result().gain() != null && !gain.parts().isEmpty());
    }
}
