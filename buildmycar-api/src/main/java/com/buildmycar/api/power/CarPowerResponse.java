package com.buildmycar.api.power;

import java.util.List;

/**
 * Potencia de un coche.
 *
 * @param total de la primera potencia a la última, con todas las piezas; null si no hay ninguna mejora completa
 * @param bestId la mejora con el CV más barato; null si no hay al menos dos que comparar
 * @param gains de la más reciente a la más antigua
 */
public record CarPowerResponse(PowerPerEuro total, Long bestId, List<PowerGainResponse> gains) {
}
