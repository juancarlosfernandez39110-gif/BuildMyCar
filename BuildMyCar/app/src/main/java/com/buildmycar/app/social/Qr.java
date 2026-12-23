package com.buildmycar.app.social;

import androidx.annotation.Nullable;

import java.util.List;

/**
 * QR de un build propio. Sin crear, modules es null. Cada fila del dibujo lleva un «1» por cuadro negro.
 * Con local, la web todavía no está en internet y el QR no sirve en otros móviles.
 */
public record Qr(boolean active, boolean local, @Nullable List<String> modules) {
}
