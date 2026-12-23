package com.buildmycar.api.photo;

/** Imagen lista para guardar: los dos tamaños en JPEG y las medidas del grande. */
record ProcessedImage(byte[] full, byte[] thumbnail, int width, int height) {
}
