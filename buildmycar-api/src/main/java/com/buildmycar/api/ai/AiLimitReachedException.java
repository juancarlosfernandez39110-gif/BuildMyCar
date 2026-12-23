package com.buildmycar.api.ai;

public class AiLimitReachedException extends RuntimeException {

	AiLimitReachedException(int dailyLimit) {
		super("Has llegado al límite de " + dailyLimit + " consultas por hoy. Vuelve mañana");
	}
}
