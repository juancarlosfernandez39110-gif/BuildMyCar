package com.buildmycar.api.social;

import java.util.List;

/**
 * El QR de un build propio. Sin crear, {@code url} y {@code modules} son null.
 *
 * @param url dirección que abre el QR
 * @param local la web todavía no está en internet: el QR no sirve en el móvil de otra persona
 * @param modules el dibujo, fila a fila: «1» es un cuadro negro y «0» uno blanco. No incluye el borde blanco
 */
public record QrResponse(boolean active, String url, boolean local, List<String> modules) {
}
