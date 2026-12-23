package com.buildmycar.api.car;

/** El coche no existe o es de otro usuario: no se distingue, para no revelar datos ajenos. */
public class CarNotFoundException extends RuntimeException {

	public CarNotFoundException() {
		super("No se ha encontrado el coche");
	}
}
