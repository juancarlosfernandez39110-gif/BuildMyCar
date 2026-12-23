package com.buildmycar.api.part;

/** Los usuarios no pueden cambiar ni borrar las piezas del catálogo. */
public class ReadOnlyPartException extends RuntimeException {

	public ReadOnlyPartException() {
		super("Las piezas del catálogo no se pueden modificar");
	}
}
