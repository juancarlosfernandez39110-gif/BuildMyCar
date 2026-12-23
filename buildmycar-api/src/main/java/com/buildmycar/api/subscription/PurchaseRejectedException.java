package com.buildmycar.api.subscription;

public class PurchaseRejectedException extends RuntimeException {

	PurchaseRejectedException(String message) {
		super(message);
	}
}
